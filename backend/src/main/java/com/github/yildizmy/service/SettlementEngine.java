package com.github.yildizmy.service;

import com.github.yildizmy.domain.entity.ReconciliationDiff;
import com.github.yildizmy.domain.entity.SettlementBatch;
import com.github.yildizmy.domain.entity.SettlementResult;
import com.github.yildizmy.domain.entity.Transaction;
import com.github.yildizmy.domain.enums.BatchStatus;
import com.github.yildizmy.domain.enums.DiffType;
import com.github.yildizmy.domain.enums.Status;
import com.github.yildizmy.dto.mapper.SettlementBatchMapper;
import com.github.yildizmy.dto.mapper.SettlementResultMapper;
import com.github.yildizmy.dto.mapper.ReconciliationDiffMapper;
import com.github.yildizmy.dto.response.SettlementBatchResponse;
import com.github.yildizmy.dto.response.SettlementResultResponse;
import com.github.yildizmy.dto.response.ReconciliationDiffResponse;
import com.github.yildizmy.exception.NoSuchElementFoundException;
import com.github.yildizmy.repository.ReconciliationDiffRepository;
import com.github.yildizmy.repository.SettlementBatchRepository;
import com.github.yildizmy.repository.SettlementResultRepository;
import com.github.yildizmy.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.github.yildizmy.common.MessageKeys.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class SettlementEngine {

    private final SettlementBatchRepository settlementBatchRepository;
    private final SettlementResultRepository settlementResultRepository;
    private final ReconciliationDiffRepository reconciliationDiffRepository;
    private final TransactionRepository transactionRepository;
    private final SettlementBatchMapper settlementBatchMapper;
    private final SettlementResultMapper settlementResultMapper;
    private final ReconciliationDiffMapper reconciliationDiffMapper;

    @Value("${settlement.chunk-size:100}")
    private int chunkSize;

    @Value("${settlement.max-retries:3}")
    private int maxRetries;

    @Transactional
    public SettlementBatchResponse executeSettlement(LocalDate settlementDate) {
        if (settlementBatchRepository.existsBySettlementDate(settlementDate)) {
            SettlementBatch existing = settlementBatchRepository.findBySettlementDate(settlementDate).orElseThrow();
            if (existing.getStatus() == BatchStatus.COMPLETED) {
                log.info("Settlement already completed for date: {}, batchId: {}", settlementDate, existing.getBatchId());
                return settlementBatchMapper.toSettlementBatchResponse(existing);
            }
            if (existing.getStatus() == BatchStatus.RUNNING) {
                log.warn("Settlement already running for date: {}, batchId: {}", settlementDate, existing.getBatchId());
                return settlementBatchMapper.toSettlementBatchResponse(existing);
            }
            return resumeSettlement(existing);
        }

        String batchId = "STL-" + settlementDate.format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"));
        SettlementBatch batch = new SettlementBatch();
        batch.setBatchId(batchId);
        batch.setSettlementDate(settlementDate);
        batch.setStatus(BatchStatus.PENDING);
        batch.setTotalRecords(0);
        batch.setSuccessCount(0);
        batch.setFailCount(0);
        batch.setCheckpoint(0);
        batch.setRetryCount(0);
        settlementBatchRepository.save(batch);

        return processBatch(batch);
    }

    @Transactional
    public SettlementBatchResponse retrySettlement(String batchId) {
        SettlementBatch batch = settlementBatchRepository.findByBatchId(batchId)
                .orElseThrow(() -> new NoSuchElementFoundException("Settlement batch not found: " + batchId));

        if (batch.getStatus() != BatchStatus.FAILED && batch.getStatus() != BatchStatus.PARTIAL) {
            log.info("Batch {} is in {} status, retry not applicable", batchId, batch.getStatus());
            return settlementBatchMapper.toSettlementBatchResponse(batch);
        }

        if (batch.getRetryCount() >= maxRetries) {
            log.error("Batch {} has exceeded max retries ({})", batchId, maxRetries);
            batch.setErrorMessage("Max retries (" + maxRetries + ") exceeded");
            settlementBatchRepository.save(batch);
            return settlementBatchMapper.toSettlementBatchResponse(batch);
        }

        batch.setRetryCount(batch.getRetryCount() + 1);
        return processBatch(batch);
    }

    private SettlementBatchResponse resumeSettlement(SettlementBatch batch) {
        log.info("Resuming settlement for date: {}, batchId: {}, checkpoint: {}",
                batch.getSettlementDate(), batch.getBatchId(), batch.getCheckpoint());
        batch.setStatus(BatchStatus.RUNNING);
        settlementBatchRepository.save(batch);
        return processBatch(batch);
    }

    private SettlementBatchResponse processBatch(SettlementBatch batch) {
        LocalDate settlementDate = batch.getSettlementDate();
        Instant startOfDay = settlementDate.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant startOfNextDay = settlementDate.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();

        try {
            batch.setStatus(BatchStatus.RUNNING);
            batch.setStartedAt(Instant.now());
            settlementBatchRepository.save(batch);

            long totalRecords = transactionRepository.countByCreatedAtBetween(startOfDay, startOfNextDay);
            batch.setTotalRecords((int) totalRecords);

            if (totalRecords == 0) {
                batch.setStatus(BatchStatus.COMPLETED);
                batch.setCompletedAt(Instant.now());
                settlementBatchRepository.save(batch);
                log.info("No transactions to settle for date: {}", settlementDate);
                return settlementBatchMapper.toSettlementBatchResponse(batch);
            }

            Map<Long, WalletAccumulator> accumulators = new HashMap<>();
            int processedCount = batch.getCheckpoint();
            int failCount = 0;
            long lastProcessedId = 0;

            if (batch.getCheckpoint() > 0) {
                lastProcessedId = findLastProcessedTransactionId(batch, startOfDay, startOfNextDay);
                loadExistingResultsToAccumulators(batch.getBatchId(), accumulators);
                processedCount = batch.getSuccessCount();
            }

            boolean hasMore = true;
            while (hasMore) {
                List<Transaction> transactions;
                if (lastProcessedId > 0) {
                    transactions = transactionRepository.findByCreatedAtBetweenAfterId(
                            startOfDay, startOfNextDay, lastProcessedId, PageRequest.of(0, chunkSize));
                } else {
                    transactions = transactionRepository.findByCreatedAtBetween(
                            startOfDay, startOfNextDay, PageRequest.of(0, chunkSize));
                }

                if (transactions.isEmpty()) {
                    hasMore = false;
                    continue;
                }

                for (Transaction tx : transactions) {
                    try {
                        processTransaction(tx, accumulators, batch.getBatchId(), settlementDate);
                        processedCount++;
                    } catch (Exception e) {
                        failCount++;
                        log.error("Error processing transaction id={} in batch {}: {}", tx.getId(), batch.getBatchId(), e.getMessage());
                        recordDiff(batch.getBatchId(), settlementDate, tx, e);
                    }
                    lastProcessedId = tx.getId();
                }

                batch.setCheckpoint(processedCount);
                batch.setSuccessCount(processedCount);
                batch.setFailCount(failCount);
                settlementBatchRepository.save(batch);

                if (transactions.size() < chunkSize) {
                    hasMore = false;
                }
            }

            saveSettlementResults(batch.getBatchId(), settlementDate, accumulators);

            batch.setStatus(failCount > 0 ? BatchStatus.PARTIAL : BatchStatus.COMPLETED);
            batch.setCompletedAt(Instant.now());
            settlementBatchRepository.save(batch);

            log.info("Settlement completed for date: {}, batchId: {}, success: {}, failed: {}",
                    settlementDate, batch.getBatchId(), processedCount, failCount);

        } catch (Exception e) {
            batch.setStatus(BatchStatus.FAILED);
            batch.setErrorMessage(e.getMessage());
            settlementBatchRepository.save(batch);
            log.error("Settlement failed for date: {}, batchId: {}: {}", settlementDate, batch.getBatchId(), e.getMessage(), e);
        }

        return settlementBatchMapper.toSettlementBatchResponse(batch);
    }

    private void processTransaction(Transaction tx, Map<Long, WalletAccumulator> accumulators,
                                     String batchId, LocalDate settlementDate) {
        if (tx.getStatus() == Status.ERROR) {
            throw new IllegalStateException("Transaction " + tx.getId() + " has ERROR status");
        }

        Long fromWalletId = tx.getFromWallet().getId();
        Long toWalletId = tx.getToWallet().getId();

        WalletAccumulator fromAcc = accumulators.computeIfAbsent(fromWalletId, WalletAccumulator::new);
        WalletAccumulator toAcc = accumulators.computeIfAbsent(toWalletId, WalletAccumulator::new);

        if (tx.getStatus() == Status.SUCCESS) {
            fromAcc.addDebit(tx.getAmount());
            toAcc.addCredit(tx.getAmount());
        } else if (tx.getStatus() == Status.PENDING) {
            fromAcc.addDebit(tx.getAmount());
            toAcc.addCredit(tx.getAmount());

            recordStatusInconsistencyDiff(batchId, settlementDate, tx);
        }
    }

    private void recordDiff(String batchId, LocalDate settlementDate, Transaction tx, Exception e) {
        ReconciliationDiff diff = new ReconciliationDiff();
        diff.setBatchId(batchId);
        diff.setSettlementDate(settlementDate);
        diff.setTransactionId(tx.getId());
        diff.setWalletId(tx.getFromWallet().getId());
        diff.setDiffType(DiffType.PROCESSING_ERROR);
        diff.setErrorDetail(e.getMessage());
        diff.setResolved(false);
        reconciliationDiffRepository.save(diff);
    }

    private void recordStatusInconsistencyDiff(String batchId, LocalDate settlementDate, Transaction tx) {
        ReconciliationDiff diff = new ReconciliationDiff();
        diff.setBatchId(batchId);
        diff.setSettlementDate(settlementDate);
        diff.setTransactionId(tx.getId());
        diff.setDiffType(DiffType.STATUS_INCONSISTENCY);
        diff.setWalletId(tx.getFromWallet().getId());
        diff.setErrorDetail("Transaction " + tx.getId() + " is still PENDING during settlement");
        diff.setResolved(false);
        reconciliationDiffRepository.save(diff);
    }

    private void saveSettlementResults(String batchId, LocalDate settlementDate, Map<Long, WalletAccumulator> accumulators) {
        for (Map.Entry<Long, WalletAccumulator> entry : accumulators.entrySet()) {
            Long walletId = entry.getKey();
            WalletAccumulator acc = entry.getValue();

            if (settlementResultRepository.existsByBatchIdAndWalletId(batchId, walletId)) {
                SettlementResult existing = settlementResultRepository.findByBatchIdAndWalletId(batchId, walletId).orElseThrow();
                existing.setTotalDebit(acc.totalDebit);
                existing.setTotalCredit(acc.totalCredit);
                existing.setNetAmount(acc.totalCredit.subtract(acc.totalDebit));
                existing.setTxCount(acc.txCount);
                settlementResultRepository.save(existing);
            } else {
                SettlementResult result = new SettlementResult();
                result.setBatchId(batchId);
                result.setSettlementDate(settlementDate);
                result.setWalletId(walletId);
                result.setTotalDebit(acc.totalDebit);
                result.setTotalCredit(acc.totalCredit);
                result.setNetAmount(acc.totalCredit.subtract(acc.totalDebit));
                result.setTxCount(acc.txCount);
                settlementResultRepository.save(result);
            }
        }
    }

    private long findLastProcessedTransactionId(SettlementBatch batch, Instant start, Instant end) {
        List<Transaction> processed = transactionRepository.findByCreatedAtBetween(
                start, end, PageRequest.of(0, batch.getCheckpoint()));
        if (processed.isEmpty()) {
            return 0;
        }
        return processed.get(processed.size() - 1).getId();
    }

    private void loadExistingResultsToAccumulators(String batchId, Map<Long, WalletAccumulator> accumulators) {
        List<SettlementResult> existingResults = settlementResultRepository.findByBatchId(batchId);
        for (SettlementResult result : existingResults) {
            WalletAccumulator acc = new WalletAccumulator(result.getWalletId());
            acc.totalDebit = result.getTotalDebit();
            acc.totalCredit = result.getTotalCredit();
            acc.txCount = result.getTxCount();
            accumulators.put(result.getWalletId(), acc);
        }
    }

    @Transactional(readOnly = true)
    public List<SettlementBatchResponse> findAllBatches() {
        return settlementBatchRepository.findAllByOrderBySettlementDateDesc()
                .stream()
                .map(settlementBatchMapper::toSettlementBatchResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public SettlementBatchResponse findBatchByBatchId(String batchId) {
        return settlementBatchRepository.findByBatchId(batchId)
                .map(settlementBatchMapper::toSettlementBatchResponse)
                .orElseThrow(() -> new NoSuchElementFoundException("Settlement batch not found: " + batchId));
    }

    @Transactional(readOnly = true)
    public SettlementBatchResponse findBatchByDate(LocalDate settlementDate) {
        return settlementBatchRepository.findBySettlementDate(settlementDate)
                .map(settlementBatchMapper::toSettlementBatchResponse)
                .orElseThrow(() -> new NoSuchElementFoundException("Settlement batch not found for date: " + settlementDate));
    }

    @Transactional(readOnly = true)
    public List<SettlementResultResponse> findResultsByBatchId(String batchId) {
        return settlementResultRepository.findByBatchId(batchId)
                .stream()
                .map(settlementResultMapper::toSettlementResultResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SettlementResultResponse> findResultsByDate(LocalDate settlementDate) {
        return settlementResultRepository.findBySettlementDate(settlementDate)
                .stream()
                .map(settlementResultMapper::toSettlementResultResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SettlementResultResponse> findResultsByWalletId(Long walletId) {
        return settlementResultRepository.findByWalletId(walletId)
                .stream()
                .map(settlementResultMapper::toSettlementResultResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReconciliationDiffResponse> findDiffsByBatchId(String batchId) {
        return reconciliationDiffRepository.findByBatchId(batchId)
                .stream()
                .map(reconciliationDiffMapper::toReconciliationDiffResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReconciliationDiffResponse> findDiffsByDate(LocalDate settlementDate) {
        return reconciliationDiffRepository.findBySettlementDate(settlementDate)
                .stream()
                .map(reconciliationDiffMapper::toReconciliationDiffResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReconciliationDiffResponse> findUnresolvedDiffs() {
        return reconciliationDiffRepository.findByResolved(false)
                .stream()
                .map(reconciliationDiffMapper::toReconciliationDiffResponse)
                .toList();
    }

    @Transactional
    public ReconciliationDiffResponse resolveDiff(Long diffId) {
        ReconciliationDiff diff = reconciliationDiffRepository.findById(diffId)
                .orElseThrow(() -> new NoSuchElementFoundException("Reconciliation diff not found: " + diffId));
        diff.setResolved(true);
        reconciliationDiffRepository.save(diff);
        return reconciliationDiffMapper.toReconciliationDiffResponse(diff);
    }

    private static class WalletAccumulator {
        Long walletId;
        BigDecimal totalDebit = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;
        int txCount = 0;

        WalletAccumulator(Long walletId) {
            this.walletId = walletId;
        }

        void addDebit(BigDecimal amount) {
            totalDebit = totalDebit.add(amount);
            txCount++;
        }

        void addCredit(BigDecimal amount) {
            totalCredit = totalCredit.add(amount);
        }
    }
}
