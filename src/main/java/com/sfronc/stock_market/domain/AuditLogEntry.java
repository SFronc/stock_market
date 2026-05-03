package com.sfronc.stock_market.domain;

public record AuditLogEntry (OperationType type, String walletId, String stockName) {
    public AuditLogEntry {
        if (type == null) throw new IllegalArgumentException("type is null, Operation type is required");
        if (walletId == null || walletId.isBlank()) throw new IllegalArgumentException("walletId is null, Operation walletId is required");
        if (stockName == null || stockName.trim().isBlank()) throw new IllegalArgumentException("stockName is null, Operation stockName is required");
    }
}
