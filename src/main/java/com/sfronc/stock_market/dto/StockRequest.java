package com.sfronc.stock_market.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record StockRequest(
        @NotNull List<@Valid @NotNull StockItemDto> stocks
        ) {
}
