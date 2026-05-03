package com.sfronc.stock_market.dto;

import java.util.List;

public record AuditLogResponse(List<AuditLogItemDto> log) {
    public AuditLogResponse {
        log = List.copyOf(log == null ? List.of() : log);
    }
}
