package com.github.yildizmy.repository;

import com.github.yildizmy.domain.entity.SettlementBatch;
import com.github.yildizmy.domain.enums.BatchStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SettlementBatchRepository extends JpaRepository<SettlementBatch, Long> {

    Optional<SettlementBatch> findByBatchId(String batchId);

    Optional<SettlementBatch> findBySettlementDate(LocalDate settlementDate);

    List<SettlementBatch> findByStatus(BatchStatus status);

    List<SettlementBatch> findAllByOrderBySettlementDateDesc();

    boolean existsBySettlementDate(LocalDate settlementDate);
}
