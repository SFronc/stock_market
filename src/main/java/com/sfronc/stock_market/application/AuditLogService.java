package com.sfronc.stock_market.application;

import com.sfronc.stock_market.domain.AuditLogEntry;
import com.sfronc.stock_market.infrastructure.AuditLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuditLogService {
    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional(readOnly = true)
    public List<AuditLogEntry> getAuditLog() {
        return auditLogRepository.findAllInOccurrenceOrder();
    }
}
