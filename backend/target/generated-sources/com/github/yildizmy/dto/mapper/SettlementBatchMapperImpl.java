package com.github.yildizmy.dto.mapper;

import com.github.yildizmy.domain.entity.SettlementBatch;
import com.github.yildizmy.dto.response.SettlementBatchResponse;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-06-15T19:37:46+0800",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.11 (Eclipse Adoptium)"
)
@Component
public class SettlementBatchMapperImpl implements SettlementBatchMapper {

    @Override
    public SettlementBatchResponse toSettlementBatchResponse(SettlementBatch entity) {
        if ( entity == null ) {
            return null;
        }

        SettlementBatchResponse settlementBatchResponse = new SettlementBatchResponse();

        settlementBatchResponse.setId( entity.getId() );
        settlementBatchResponse.setBatchId( entity.getBatchId() );
        settlementBatchResponse.setStatus( entity.getStatus() );
        settlementBatchResponse.setTotalRecords( entity.getTotalRecords() );
        settlementBatchResponse.setSuccessCount( entity.getSuccessCount() );
        settlementBatchResponse.setFailCount( entity.getFailCount() );
        settlementBatchResponse.setCheckpoint( entity.getCheckpoint() );
        settlementBatchResponse.setRetryCount( entity.getRetryCount() );
        settlementBatchResponse.setErrorMessage( entity.getErrorMessage() );

        formatDates( settlementBatchResponse, entity );

        return settlementBatchResponse;
    }
}
