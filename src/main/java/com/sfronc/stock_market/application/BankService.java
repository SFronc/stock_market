package com.sfronc.stock_market.application;

import com.sfronc.stock_market.domain.BadRequestDomainException;
import com.sfronc.stock_market.domain.StockItem;
import com.sfronc.stock_market.infrastructure.BankStockRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class BankService {
    private final BankStockRepository bankStockRepository;

    public BankService(BankStockRepository bankStockRepository) {
        this.bankStockRepository = bankStockRepository;
    }

    @Transactional(readOnly = true)
    public List<StockItem> getStocks() {
        return bankStockRepository.findAll();
    }

    @Transactional
    public void replaceStocks(List<StockItem> stocks) {
        ensureUniqueStockNames(stocks);
        bankStockRepository.replaceAll(stocks);
    }

    private void ensureUniqueStockNames(List<StockItem> stocks) {
        Set<String> names = new HashSet<>();

        for (StockItem stock : stocks) {
            if (!names.add(stock.name())) {
                throw new BadRequestDomainException("Duplicate stock name: " + stock.name());
            }
        }
    }
}
