package com.github.yildizmy.repository;

import com.github.yildizmy.domain.entity.SettlementResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SettlementResultRepository extends JpaRepository<SettlementResult, Long> {

    List<SettlementResult> findByBatchId(String batchId);

    List<SettlementResult> findBySettlementDate(LocalDate settlementDate);

    List<SettlementResult> findByWalletId(Long walletId);

    Optional<SettlementResult> findByBatchIdAndWalletId(String batchId, Long walletId);

    boolean existsByBatchIdAndWalletId(String batchId, Long walletId);
}
