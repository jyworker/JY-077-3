package com.github.yildizmy.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum DiffType {

    AMOUNT_MISMATCH("AmountMismatch"),
    MISSING_TRANSACTION("MissingTransaction"),
    DUPLICATE_TRANSACTION("DuplicateTransaction"),
    STATUS_INCONSISTENCY("StatusInconsistency"),
    PROCESSING_ERROR("ProcessingError");

    private String label;
}
