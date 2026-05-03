package com.sfronc.stock_market.application;

import com.sfronc.stock_market.domain.BadRequestDomainException;
import com.sfronc.stock_market.domain.StockItem;
import com.sfronc.stock_market.infrastructure.BankStockRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class BankServiceTest {
    @Mock
    private BankStockRepository bankStockRepository;

    @InjectMocks
    private BankService bankService;

    @Test
    void shouldRejectDuplicateStockNames() {
        List<StockItem> stocks = List.of(
                new StockItem("stock1", 10),
                new StockItem("stock1", 20)
        );

        assertThatThrownBy(() -> bankService.replaceStocks(stocks)).isInstanceOf(BadRequestDomainException.class).hasMessageContaining("Duplicate stock name");

        verify(bankStockRepository, never()).replaceAll(stocks);
    }
}
