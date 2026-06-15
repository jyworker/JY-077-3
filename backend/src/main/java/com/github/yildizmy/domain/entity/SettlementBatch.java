package com.github.yildizmy.domain.entity;

import com.github.yildizmy.domain.enums.BatchStatus;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@EqualsAndHashCode(of = {"batchId"})
@Table(indexes = {
        @Index(name = "idx_settlement_batch_status", columnList = "status")
})
public class SettlementBatch {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "settlement_batch_seq_gen"
    )
    @SequenceGenerator(
            name = "settlement_batch_seq_gen",
            sequenceName = "settlement_batch_seq",
            allocationSize = 1
    )
    private Long id;

    @Column(length = 64, nullable = false, unique = true)
    private String batchId;

    @Column(nullable = false)
    private LocalDate settlementDate;

    @Column(length = 20, nullable = false)
    @Enumerated(EnumType.STRING)
    private BatchStatus status;

    @Column(nullable = false)
    private int totalRecords;

    @Column(nullable = false)
    private int successCount;

    @Column(nullable = false)
    private int failCount;

    @Column(nullable = false)
    private int checkpoint;

    @Column(nullable = false)
    private int retryCount;

    @Column(columnDefinition = "TEXT")
    private String errorMessage;

    private Instant startedAt;

    private Instant completedAt;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}
