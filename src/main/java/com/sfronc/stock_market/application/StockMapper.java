package com.sfronc.stock_market.application;

import com.sfronc.stock_market.domain.AuditLogEntry;
import com.sfronc.stock_market.domain.StockItem;
import com.sfronc.stock_market.domain.Wallet;
import com.sfronc.stock_market.dto.AuditLogItemDto;
import com.sfronc.stock_market.dto.StockItemDto;
import com.sfronc.stock_market.dto.WalletResponse;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class StockMapper {
    public StockItem toDomain(StockItemDto dto) {
        return new StockItem(dto.name(), dto.quantity());
    }

    public StockItemDto toDto(StockItem item) {
        return new StockItemDto(item.name(), item.quantity());
    }

    public List<StockItemDto> toStockDtoList(List<StockItem> items) {
        return items.stream()
                .map(this::toDto)
                .toList();
    }

    public WalletResponse toWalletResponse(Wallet wallet) {
        return new WalletResponse(wallet.id(), toStockDtoList(wallet.stocks()));
    }

    public AuditLogItemDto toAuditDto(AuditLogEntry auditLogEntry) {
        return new AuditLogItemDto(
                auditLogEntry.type(),
                auditLogEntry.walletId(),
                auditLogEntry.stockName()
        );
    }
}
