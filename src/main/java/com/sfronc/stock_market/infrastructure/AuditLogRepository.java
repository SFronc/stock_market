package com.sfronc.stock_market.infrastructure;

import com.sfronc.stock_market.domain.AuditLogEntry;
import com.sfronc.stock_market.domain.OperationType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class AuditLogRepository {
    private final JdbcTemplate jdbcTemplate;

    private static final int MAX_LOG_SIZE = 1000;

    public AuditLogRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void append(OperationType type, String walletId, String stockName) {
        jdbcTemplate.update(
                "INSERT INTO audit_log(type, wallet_id, stock_name) VALUES (?, ?, ?)",
                type.getWireValue(),
                walletId,
                stockName
        );

        pruneOldEntries();
    }

    public List<AuditLogEntry> findAllInOccurrenceOrder() {
        return jdbcTemplate.query(
                "SELECT type, wallet_id, stock_name FROM audit_log ORDER BY id ASC",
                (rs, rowNum) -> new AuditLogEntry(
                        OperationType.fromWireValue(rs.getString("type")),
                        rs.getString("wallet_id"),
                        rs.getString("stock_name")
                )
        );
    }

    private void pruneOldEntries() {
        jdbcTemplate.update(
                "DELETE FROM audit_log WHERE id IN (SELECT id FROM audit_log ORDER BY id DESC OFFSET ?)",
                MAX_LOG_SIZE
        );
    }
}
