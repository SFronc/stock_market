package com.sfronc.stock_market.application;

import com.sfronc.stock_market.domain.BadRequestDomainException;
import com.sfronc.stock_market.domain.NotFoundDomainException;
import com.sfronc.stock_market.domain.OperationType;
import com.sfronc.stock_market.domain.StockItem;
import com.sfronc.stock_market.infrastructure.AuditLogRepository;
import com.sfronc.stock_market.infrastructure.BankStockRepository;
import com.sfronc.stock_market.infrastructure.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TradingService {
    private final BankStockRepository bankStockRepository;
    private final WalletRepository walletRepository;
    private final AuditLogRepository auditLogRepository;

    public TradingService(BankStockRepository bsr, WalletRepository wr, AuditLogRepository aud) {
        bankStockRepository = bsr;
        walletRepository = wr;
        auditLogRepository = aud;
    }

    @Transactional
    public void execute(String walletId, String stockName, OperationType operationType) {
        StockItem bankStock = bankStockRepository.findByNameForUpdate(stockName)
                .orElseThrow(() -> new NotFoundDomainException("Stock not found: " + stockName));

        if (operationType == OperationType.BUY) {
            buy(walletId, stockName, bankStock.quantity());
        }
        else if (operationType == OperationType.SELL) {
            sell(walletId, stockName);
        }
        else throw new BadRequestDomainException("Unsupported operation type: " + operationType);

        auditLogRepository.append(operationType, walletId, stockName);
    }

    private void buy(String walletId, String stockName, long quantity) {
        if (quantity <= 0) {
            throw new BadRequestDomainException("No stock available in bank: " + stockName);
        }

        walletRepository.createIfAbsent(walletId);
        bankStockRepository.decrease(stockName, 1);
        walletRepository.increaseStock(walletId, stockName, 1);
    }

    private void sell(String walletId, String stockName) {
        walletRepository.createIfAbsent(walletId);

        long walletQuantity = walletRepository.findStockQuantityForUpdate(walletId, stockName).orElse(0L);

        if (walletQuantity <= 0) {
            throw new BadRequestDomainException("No stock available in wallet: " + stockName);
        }

        walletRepository.decreaseStock(walletId, stockName, 1);
        bankStockRepository.increase(stockName, 1);
    }

}
