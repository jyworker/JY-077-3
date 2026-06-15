package com.github.yildizmy.dto.response;

import com.github.yildizmy.domain.enums.BatchStatus;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SettlementBatchResponse {

    private Long id;
    private String batchId;
    private String settlementDate;
    private BatchStatus status;
    private int totalRecords;
    private int successCount;
    private int failCount;
    private int checkpoint;
    private int retryCount;
    private String errorMessage;
    private String startedAt;
    private String completedAt;
    private String createdAt;
    private String updatedAt;
}
