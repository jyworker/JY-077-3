package com.github.yildizmy.controller;

import com.github.yildizmy.dto.response.ReconciliationDiffResponse;
import com.github.yildizmy.dto.response.SettlementBatchResponse;
import com.github.yildizmy.dto.response.SettlementResultResponse;
import com.github.yildizmy.service.SettlementEngine;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/settlements")
@RequiredArgsConstructor
public class SettlementController {

    private final SettlementEngine settlementEngine;

    @PreAuthorize("hasRole(T(com.github.yildizmy.domain.enums.RoleType).ROLE_ADMIN)")
    @PostMapping("/execute")
    public ResponseEntity<SettlementBatchResponse> executeSettlement(
            @RequestParam @DateTimeFormat(pattern = "dd.MM.yyyy") LocalDate date) {
        final SettlementBatchResponse response = settlementEngine.executeSettlement(date);
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole(T(com.github.yildizmy.domain.enums.RoleType).ROLE_ADMIN)")
    @PostMapping("/retry/{batchId}")
    public ResponseEntity<SettlementBatchResponse> retrySettlement(@PathVariable String batchId) {
        final SettlementBatchResponse response = settlementEngine.retrySettlement(batchId);
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole(T(com.github.yildizmy.domain.enums.RoleType).ROLE_USER)")
    @GetMapping("/batches")
    public ResponseEntity<List<SettlementBatchResponse>> findAllBatches() {
        final List<SettlementBatchResponse> response = settlementEngine.findAllBatches();
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole(T(com.github.yildizmy.domain.enums.RoleType).ROLE_USER)")
    @GetMapping("/batches/{batchId}")
    public ResponseEntity<SettlementBatchResponse> findBatchByBatchId(@PathVariable String batchId) {
        final SettlementBatchResponse response = settlementEngine.findBatchByBatchId(batchId);
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole(T(com.github.yildizmy.domain.enums.RoleType).ROLE_USER)")
    @GetMapping("/batches/date/{date}")
    public ResponseEntity<SettlementBatchResponse> findBatchByDate(
            @PathVariable @DateTimeFormat(pattern = "dd.MM.yyyy") LocalDate date) {
        final SettlementBatchResponse response = settlementEngine.findBatchByDate(date);
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole(T(com.github.yildizmy.domain.enums.RoleType).ROLE_USER)")
    @GetMapping("/results/batch/{batchId}")
    public ResponseEntity<List<SettlementResultResponse>> findResultsByBatchId(@PathVariable String batchId) {
        final List<SettlementResultResponse> response = settlementEngine.findResultsByBatchId(batchId);
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole(T(com.github.yildizmy.domain.enums.RoleType).ROLE_USER)")
    @GetMapping("/results/date/{date}")
    public ResponseEntity<List<SettlementResultResponse>> findResultsByDate(
            @PathVariable @DateTimeFormat(pattern = "dd.MM.yyyy") LocalDate date) {
        final List<SettlementResultResponse> response = settlementEngine.findResultsByDate(date);
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole(T(com.github.yildizmy.domain.enums.RoleType).ROLE_USER)")
    @GetMapping("/results/wallet/{walletId}")
    public ResponseEntity<List<SettlementResultResponse>> findResultsByWalletId(@PathVariable Long walletId) {
        final List<SettlementResultResponse> response = settlementEngine.findResultsByWalletId(walletId);
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole(T(com.github.yildizmy.domain.enums.RoleType).ROLE_USER)")
    @GetMapping("/diffs/batch/{batchId}")
    public ResponseEntity<List<ReconciliationDiffResponse>> findDiffsByBatchId(@PathVariable String batchId) {
        final List<ReconciliationDiffResponse> response = settlementEngine.findDiffsByBatchId(batchId);
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole(T(com.github.yildizmy.domain.enums.RoleType).ROLE_USER)")
    @GetMapping("/diffs/date/{date}")
    public ResponseEntity<List<ReconciliationDiffResponse>> findDiffsByDate(
            @PathVariable @DateTimeFormat(pattern = "dd.MM.yyyy") LocalDate date) {
        final List<ReconciliationDiffResponse> response = settlementEngine.findDiffsByDate(date);
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole(T(com.github.yildizmy.domain.enums.RoleType).ROLE_USER)")
    @GetMapping("/diffs/unresolved")
    public ResponseEntity<List<ReconciliationDiffResponse>> findUnresolvedDiffs() {
        final List<ReconciliationDiffResponse> response = settlementEngine.findUnresolvedDiffs();
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole(T(com.github.yildizmy.domain.enums.RoleType).ROLE_ADMIN)")
    @PutMapping("/diffs/{diffId}/resolve")
    public ResponseEntity<ReconciliationDiffResponse> resolveDiff(@PathVariable Long diffId) {
        final ReconciliationDiffResponse response = settlementEngine.resolveDiff(diffId);
        return ResponseEntity.ok(response);
    }
}
