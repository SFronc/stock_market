package com.sfronc.stock_market.dto;

import com.sfronc.stock_market.domain.OperationType;
import jakarta.validation.constraints.NotNull;

public record TradeRequest(
        @NotNull OperationType type
        ) {
}
