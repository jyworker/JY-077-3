package com.github.yildizmy.dto.mapper;

import com.github.yildizmy.domain.entity.SettlementResult;
import com.github.yildizmy.dto.response.SettlementResultResponse;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

import static com.github.yildizmy.common.Constants.DATE_TIME_FORMAT;

@Mapper(componentModel = "spring")
public interface SettlementResultMapper {

    @Mapping(target = "settlementDate", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    SettlementResultResponse toSettlementResultResponse(SettlementResult entity);

    @AfterMapping
    default void formatDates(@MappingTarget SettlementResultResponse dto, SettlementResult entity) {
        if (entity.getSettlementDate() != null) {
            dto.setSettlementDate(entity.getSettlementDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));
        }
        if (entity.getCreatedAt() != null) {
            LocalDateTime datetime = LocalDateTime.ofInstant(entity.getCreatedAt(), ZoneOffset.UTC);
            dto.setCreatedAt(DateTimeFormatter.ofPattern(DATE_TIME_FORMAT).format(datetime));
        }
    }
}
