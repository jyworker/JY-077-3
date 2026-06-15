package com.github.yildizmy.dto.mapper;

import com.github.yildizmy.domain.entity.SettlementResult;
import com.github.yildizmy.dto.response.SettlementResultResponse;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-06-15T19:37:47+0800",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.11 (Eclipse Adoptium)"
)
@Component
public class SettlementResultMapperImpl implements SettlementResultMapper {

    @Override
    public SettlementResultResponse toSettlementResultResponse(SettlementResult entity) {
        if ( entity == null ) {
            return null;
        }

        SettlementResultResponse settlementResultResponse = new SettlementResultResponse();

        settlementResultResponse.setId( entity.getId() );
        settlementResultResponse.setBatchId( entity.getBatchId() );
        settlementResultResponse.setWalletId( entity.getWalletId() );
        settlementResultResponse.setTotalDebit( entity.getTotalDebit() );
        settlementResultResponse.setTotalCredit( entity.getTotalCredit() );
        settlementResultResponse.setNetAmount( entity.getNetAmount() );
        settlementResultResponse.setTxCount( entity.getTxCount() );

        formatDates( settlementResultResponse, entity );

        return settlementResultResponse;
    }
}
