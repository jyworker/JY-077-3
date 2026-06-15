package com.github.yildizmy.dto.response;

import com.github.yildizmy.domain.enums.DiffType;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ReconciliationDiffResponse {

    private Long id;
    private String batchId;
    private String settlementDate;
    private Long transactionId;
    private Long walletId;
    private DiffType diffType;
    private BigDecimal expectedAmount;
    private BigDecimal actualAmount;
    private BigDecimal diffAmount;
    private String errorDetail;
    private boolean resolved;
    private String createdAt;
}
