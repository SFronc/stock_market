package com.sfronc.stock_market.presentation;

import com.sfronc.stock_market.application.AuditLogService;
import com.sfronc.stock_market.application.StockMapper;
import com.sfronc.stock_market.dto.AuditLogResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuditLogController {
    private final AuditLogService auditLogService;
    private final StockMapper stockMapper;

    public AuditLogController(AuditLogService auditLogService, StockMapper stockMapper) {
        this.auditLogService = auditLogService;
        this.stockMapper = stockMapper;
    }

    @GetMapping("/log")
    public AuditLogResponse getLog() {
        return new AuditLogResponse(
                auditLogService.getAuditLog().stream()
                        .map(stockMapper::toAuditDto)
                        .toList()
        );
    }
}
