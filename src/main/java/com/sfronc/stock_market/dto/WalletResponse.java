package com.sfronc.stock_market.dto;

import java.util.List;

public record WalletResponse(String id, List<StockItemDto> stocks) {
    public WalletResponse {
        stocks = List.copyOf(stocks == null ? List.of() : stocks);
    }
}
