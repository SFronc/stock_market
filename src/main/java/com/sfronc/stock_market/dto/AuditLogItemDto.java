package com.sfronc.stock_market.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.sfronc.stock_market.domain.OperationType;

public record AuditLogItemDto(
        OperationType type,
        @JsonProperty("wallet_id") String walletId,
        @JsonProperty("stock_name") String stockName
) {
}
