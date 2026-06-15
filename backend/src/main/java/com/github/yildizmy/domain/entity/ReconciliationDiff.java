package com.github.yildizmy.domain.entity;

import com.github.yildizmy.domain.enums.DiffType;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@EqualsAndHashCode(of = {"id"})
@Table(indexes = {
        @Index(name = "idx_reconciliation_diff_batch_id", columnList = "batch_id"),
        @Index(name = "idx_reconciliation_diff_resolved", columnList = "resolved"),
        @Index(name = "idx_reconciliation_diff_type", columnList = "diff_type")
})
public class ReconciliationDiff {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "reconciliation_diff_seq_gen"
    )
    @SequenceGenerator(
            name = "reconciliation_diff_seq_gen",
            sequenceName = "reconciliation_diff_seq",
            allocationSize = 1
    )
    private Long id;

    @Column(length = 64, nullable = false)
    private String batchId;

    @Column(nullable = false)
    private LocalDate settlementDate;

    private Long transactionId;

    private Long walletId;

    @Column(length = 30, nullable = false)
    @Enumerated(EnumType.STRING)
    private DiffType diffType;

    @Column(precision = 19, scale = 4)
    private BigDecimal expectedAmount;

    @Column(precision = 19, scale = 4)
    private BigDecimal actualAmount;

    @Column(precision = 19, scale = 4)
    private BigDecimal diffAmount;

    @Column(columnDefinition = "TEXT")
    private String errorDetail;

    @Column(nullable = false)
    private boolean resolved;

    @Column(nullable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}
