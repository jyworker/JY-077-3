package com.github.yildizmy.dto.response;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SettlementResultResponse {

    private Long id;
    private String batchId;
    private String settlementDate;
    private Long walletId;
    private BigDecimal totalDebit;
    private BigDecimal totalCredit;
    private BigDecimal netAmount;
    private int txCount;
    private String createdAt;
}
