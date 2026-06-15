package com.github.yildizmy.repository;

import com.github.yildizmy.domain.entity.Transaction;
import com.github.yildizmy.domain.enums.Status;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Optional<Transaction> findByReferenceNumber(UUID referenceNumber);

    @Query(value = "SELECT t " +
            "FROM Transaction t " +
            "LEFT JOIN Wallet w ON w.id IN (t.fromWallet.id, t.toWallet.id) " +
            "WHERE w.user.id = :userId " +
            "ORDER BY t.createdAt DESC")
    List<Transaction> findAllByUserId(@Param("userId") Long userId);

    @Query("SELECT t FROM Transaction t WHERE t.createdAt >= :start AND t.createdAt < :end ORDER BY t.id ASC")
    List<Transaction> findByCreatedAtBetween(@Param("start") Instant start, @Param("end") Instant end, Pageable pageable);

    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.createdAt >= :start AND t.createdAt < :end")
    long countByCreatedAtBetween(@Param("start") Instant start, @Param("end") Instant end);

    @Query("SELECT t FROM Transaction t WHERE t.createdAt >= :start AND t.createdAt < :end AND t.status = :status ORDER BY t.id ASC")
    List<Transaction> findByCreatedAtBetweenAndStatus(@Param("start") Instant start, @Param("end") Instant end, @Param("status") Status status, Pageable pageable);

    @Query("SELECT t FROM Transaction t WHERE t.id > :afterId AND t.createdAt >= :start AND t.createdAt < :end ORDER BY t.id ASC")
    List<Transaction> findByCreatedAtBetweenAfterId(@Param("start") Instant start, @Param("end") Instant end, @Param("afterId") Long afterId, Pageable pageable);
}
