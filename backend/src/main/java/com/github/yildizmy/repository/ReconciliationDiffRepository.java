package com.github.yildizmy.repository;

import com.github.yildizmy.domain.entity.ReconciliationDiff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReconciliationDiffRepository extends JpaRepository<ReconciliationDiff, Long> {

    List<ReconciliationDiff> findByBatchId(String batchId);

    List<ReconciliationDiff> findBySettlementDate(LocalDate settlementDate);

    List<ReconciliationDiff> findByResolved(boolean resolved);

    List<ReconciliationDiff> findByBatchIdAndResolved(String batchId, boolean resolved);
}
