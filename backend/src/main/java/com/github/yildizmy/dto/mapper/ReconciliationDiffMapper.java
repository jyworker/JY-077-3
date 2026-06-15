package com.github.yildizmy.dto.mapper;

import com.github.yildizmy.domain.entity.ReconciliationDiff;
import com.github.yildizmy.dto.response.ReconciliationDiffResponse;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

import static com.github.yildizmy.common.Constants.DATE_TIME_FORMAT;

@Mapper(componentModel = "spring")
public interface ReconciliationDiffMapper {

    @Mapping(target = "settlementDate", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    ReconciliationDiffResponse toReconciliationDiffResponse(ReconciliationDiff entity);

    @AfterMapping
    default void formatDates(@MappingTarget ReconciliationDiffResponse dto, ReconciliationDiff entity) {
        if (entity.getSettlementDate() != null) {
            dto.setSettlementDate(entity.getSettlementDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));
        }
        if (entity.getCreatedAt() != null) {
            LocalDateTime datetime = LocalDateTime.ofInstant(entity.getCreatedAt(), ZoneOffset.UTC);
            dto.setCreatedAt(DateTimeFormatter.ofPattern(DATE_TIME_FORMAT).format(datetime));
        }
    }
}
