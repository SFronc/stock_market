package com.sfronc.stock_market.infrastructure;

import com.sfronc.stock_market.domain.StockItem;
import com.sfronc.stock_market.domain.Wallet;
import com.sfronc.stock_market.dto.StockItemDto;
import com.sfronc.stock_market.dto.WalletResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class WalletRepository {
    private final JdbcTemplate jdbcTemplate;

    public WalletRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void createIfAbsent(String walletId) {
        jdbcTemplate.update(
                "INSERT INTO wallet(id) VALUES (?) ON CONFLICT (id) DO NOTHING",
                walletId
        );
    }

    public Optional<Wallet> findById(String walletId) {
        Boolean exists = jdbcTemplate.queryForObject(
                "SELECT EXISTS(SELECT 1 FROM wallet WHERE id = ?)",
                Boolean.class,
                walletId
        );

        if (!Boolean.TRUE.equals(exists)) {
            return Optional.empty();
        }

        return Optional.of(new Wallet(walletId, findStocksByWalletId(walletId)));
    }

    public List<StockItem> findStocksByWalletId(String walletId) {
        return jdbcTemplate.query(
                "SELECT stock_name AS name, quantity FROM wallet_stock WHERE wallet_id = ? AND quantity > 0 ORDER BY stock_name ASC",
                (rs, rowNum) -> new StockItem(rs.getString("name"), rs.getLong("quantity")),
                walletId
        );
    }

    public Optional<Long> findStockQuantityForUpdate(String walletId, String stockName) {
        return jdbcTemplate.query(
                "SELECT quantity FROM wallet_stock WHERE wallet_id = ? AND stock_name = ? FOR UPDATE",
                rs -> rs.next() ? Optional.of(rs.getLong("quantity")) : Optional.empty(),
                walletId,
                stockName
        );
    }

    public long getStockQuantity(String walletId, String stockName) {
        Long quantity = jdbcTemplate.queryForObject(
                "SELECT COALESCE((SELECT quantity FROM wallet_stock WHERE wallet_id = ? AND stock_name = ?), 0)",
                Long.class,
                walletId,
                stockName
        );

        return quantity == null ? 0L : quantity;
    }

    public void increaseStock(String walletId, String stockName, long delta) {
        jdbcTemplate.update(
                "INSERT INTO wallet_stock(wallet_id, stock_name, quantity) VALUES (?, ?, ?) ON CONFLICT (wallet_id, stock_name) DO UPDATE SET quantity = wallet_stock.quantity + EXCLUDED.quantity",
                walletId,
                stockName,
                delta
        );
    }

    public void decreaseStock(String walletId, String stockName, long delta) {
        jdbcTemplate.update(
                "UPDATE wallet_stock SET quantity = quantity - ? WHERE wallet_id = ? AND stock_name = ?",
                delta,
                walletId,
                stockName
        );

        jdbcTemplate.update(
                "DELETE FROM wallet_stock WHERE wallet_id = ? and stock_name = ? AND quantity = 0",
                walletId,
                stockName
        );
    }

}
