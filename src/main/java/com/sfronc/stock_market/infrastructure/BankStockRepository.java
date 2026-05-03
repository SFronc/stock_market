package com.sfronc.stock_market.infrastructure;

import com.sfronc.stock_market.domain.StockItem;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

@Repository
public class BankStockRepository {
    private final JdbcTemplate jdbcTemplate;

    public BankStockRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<StockItem> findAll() {
        return jdbcTemplate.query(
                "SELECT name, quantity FROM bank_stock ORDER BY name ASC",
                (rs, rowNum) -> new StockItem(rs.getString("name"), rs.getLong("quantity"))
        );
    }

    public Optional<StockItem> findByNameForUpdate(String stockName) {
        return jdbcTemplate.query(
                "SELECT name, quantity FROM bank_stock WHERE name = ? FOR UPDATE",
                rs -> {
                    if (!rs.next()) {
                        return Optional.empty();
                    }
                    return Optional.of(new StockItem(rs.getString("name"), rs.getLong("quantity")));
                },
                stockName
        );
    }

    public boolean existsByName(String name) {
        Boolean exists = jdbcTemplate.queryForObject(
                "SELECT EXISTS(SELECT 1 FROM bank_stock WHERE name = ?)",
                Boolean.class,
                name
        );
        return Boolean.TRUE.equals(exists);
    }

    public void replaceAll(List<StockItem> stockItems) {
        jdbcTemplate.execute("LOCK TABLE bank_stock IN EXCLUSIVE MODE");
        jdbcTemplate.update("DELETE FROM bank_stock");

        jdbcTemplate.batchUpdate(
                "INSERT INTO bank_stock(name, quantity) VALUES (?, ?)",
                stockItems,
                100,
                (PreparedStatement statement, StockItem stockItem) -> {
                    statement.setString(1, stockItem.name());
                    statement.setLong(2, stockItem.quantity());
                }
        );
    }

    public void increase(String stockName, long delta) {
        jdbcTemplate.update(
                "UPDATE bank_stock SET quantity = quantity + ? WHERE name = ?",
                delta,
                stockName
        );
    }

    public void decrease(String stockName, long delta) {
        jdbcTemplate.update(
                "UPDATE bank_stock SET quantity = quantity - ? WHERE name = ?",
                delta,
                stockName
        );
    }
}
