package com.github.yildizmy.dto.mapper;

import com.github.yildizmy.domain.entity.ReconciliationDiff;
import com.github.yildizmy.dto.response.ReconciliationDiffResponse;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-06-15T19:37:47+0800",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.11 (Eclipse Adoptium)"
)
@Component
public class ReconciliationDiffMapperImpl implements ReconciliationDiffMapper {

    @Override
    public ReconciliationDiffResponse toReconciliationDiffResponse(ReconciliationDiff entity) {
        if ( entity == null ) {
            return null;
        }

        ReconciliationDiffResponse reconciliationDiffResponse = new ReconciliationDiffResponse();

        reconciliationDiffResponse.setId( entity.getId() );
        reconciliationDiffResponse.setBatchId( entity.getBatchId() );
        reconciliationDiffResponse.setTransactionId( entity.getTransactionId() );
        reconciliationDiffResponse.setWalletId( entity.getWalletId() );
        reconciliationDiffResponse.setDiffType( entity.getDiffType() );
        reconciliationDiffResponse.setExpectedAmount( entity.getExpectedAmount() );
        reconciliationDiffResponse.setActualAmount( entity.getActualAmount() );
        reconciliationDiffResponse.setDiffAmount( entity.getDiffAmount() );
        reconciliationDiffResponse.setErrorDetail( entity.getErrorDetail() );
        reconciliationDiffResponse.setResolved( entity.isResolved() );

        formatDates( reconciliationDiffResponse, entity );

        return reconciliationDiffResponse;
    }
}
