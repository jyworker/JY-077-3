package com.github.yildizmy.domain.entity;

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
@EqualsAndHashCode(of = {"batchId", "walletId"})
@Table(indexes = {
        @Index(name = "idx_settlement_result_batch_id", columnList = "batch_id"),
        @Index(name = "idx_settlement_result_wallet_id", columnList = "wallet_id"),
        @Index(name = "idx_settlement_result_date", columnList = "settlement_date")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uc_settlement_result_batch_wallet", columnNames = {"batch_id", "wallet_id"})
})
public class SettlementResult {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "settlement_result_seq_gen"
    )
    @SequenceGenerator(
            name = "settlement_result_seq_gen",
            sequenceName = "settlement_result_seq",
            allocationSize = 1
    )
    private Long id;

    @Column(length = 64, nullable = false)
    private String batchId;

    @Column(nullable = false)
    private LocalDate settlementDate;

    @Column(nullable = false)
    private Long walletId;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal totalDebit;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal totalCredit;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal netAmount;

    @Column(nullable = false)
    private int txCount;

    @Column(nullable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}
