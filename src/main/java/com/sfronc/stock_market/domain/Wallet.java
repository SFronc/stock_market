package com.sfronc.stock_market.domain;

import java.util.List;

public record Wallet (String id, List<StockItem> stocks) {
    public Wallet {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("id cannot be blank");
        stocks = List.copyOf(stocks == null ? List.of() : stocks);
    }
}