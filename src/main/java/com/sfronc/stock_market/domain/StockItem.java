package com.sfronc.stock_market.domain;

public record StockItem(String name, long quantity) {
    public StockItem {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Stock item name cannot be null or empty");
        if (quantity < 0) throw new IllegalArgumentException("Stock item quantity cannot be negative");
    }
}
