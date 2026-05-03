package com.sfronc.stock_market.dto;

import java.util.List;

public record StockResponse(List<StockItemDto> stocks) {
    public StockResponse {
        stocks = List.copyOf(stocks == null ? List.of() : stocks);
    }
}
