package com.sfronc.stock_market.application;

import com.sfronc.stock_market.domain.NotFoundDomainException;
import com.sfronc.stock_market.domain.Wallet;
import com.sfronc.stock_market.dto.WalletResponse;
import com.sfronc.stock_market.infrastructure.BankStockRepository;
import com.sfronc.stock_market.infrastructure.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WalletService {
    private final WalletRepository walletRepository;
    private final BankStockRepository bankStockRepository;

    public WalletService(WalletRepository walletRepository, BankStockRepository bankStockRepository) {
        this.walletRepository = walletRepository;
        this.bankStockRepository = bankStockRepository;
    }

    @Transactional(readOnly = true)
    public Wallet getWallet(String walletId) {
        return walletRepository.findById(walletId).orElseThrow(() -> new NotFoundDomainException("Wallet not found: " + walletId));
    }

    @Transactional(readOnly = true)
    public long getWalletStockQuantity(String walletId, String stockName) {
        if (!bankStockRepository.existsByName(stockName)) {
            throw new NotFoundDomainException("Stock not found: " + stockName);
        }

        walletRepository.findById(walletId).orElseThrow(() -> new NotFoundDomainException("Wallet not found: " + walletId));

        return walletRepository.getStockQuantity(walletId, stockName);
    }
}
