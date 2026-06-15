package com.github.yildizmy.dto.mapper;

import com.github.yildizmy.domain.entity.SettlementBatch;
import com.github.yildizmy.dto.response.SettlementBatchResponse;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

import static com.github.yildizmy.common.Constants.DATE_TIME_FORMAT;

@Mapper(componentModel = "spring")
public interface SettlementBatchMapper {

    @Mapping(target = "settlementDate", ignore = true)
    @Mapping(target = "startedAt", ignore = true)
    @Mapping(target = "completedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    SettlementBatchResponse toSettlementBatchResponse(SettlementBatch entity);

    @AfterMapping
    default void formatDates(@MappingTarget SettlementBatchResponse dto, SettlementBatch entity) {
        if (entity.getSettlementDate() != null) {
            dto.setSettlementDate(entity.getSettlementDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));
        }
        if (entity.getStartedAt() != null) {
            dto.setStartedAt(formatInstant(entity.getStartedAt()));
        }
        if (entity.getCompletedAt() != null) {
            dto.setCompletedAt(formatInstant(entity.getCompletedAt()));
        }
        if (entity.getCreatedAt() != null) {
            dto.setCreatedAt(formatInstant(entity.getCreatedAt()));
        }
        if (entity.getUpdatedAt() != null) {
            dto.setUpdatedAt(formatInstant(entity.getUpdatedAt()));
        }
    }

    private String formatInstant(java.time.Instant instant) {
        LocalDateTime datetime = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
        return DateTimeFormatter.ofPattern(DATE_TIME_FORMAT).format(datetime);
    }
}
