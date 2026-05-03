package com.sfronc.stock_market.application;

import com.sfronc.stock_market.domain.BadRequestDomainException;
import com.sfronc.stock_market.domain.NotFoundDomainException;
import com.sfronc.stock_market.domain.OperationType;
import com.sfronc.stock_market.domain.StockItem;
import com.sfronc.stock_market.infrastructure.AuditLogRepository;
import com.sfronc.stock_market.infrastructure.BankStockRepository;
import com.sfronc.stock_market.infrastructure.WalletRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TradingServiceTest {
    @Mock
    private BankStockRepository bankStockRepository;

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private AuditLogRepository auditLogRepository;

    @InjectMocks
    private TradingService tradingService;

    @Test
    void shouldBuySingleStockAndAuditOnlySuccessfulOperation() {
        when(bankStockRepository.findByNameForUpdate("stock1"))
                .thenReturn(Optional.of(new StockItem("stock1", 5)));

        tradingService.execute("wallet1", "stock1", OperationType.BUY);

        verify(walletRepository).createIfAbsent("wallet1");
        verify(bankStockRepository).decrease("stock1", 1);
        verify(walletRepository).increaseStock("wallet1", "stock1", 1);
        verify(auditLogRepository).append(OperationType.BUY, "wallet1", "stock1");
    }

    @Test
    void shouldReturnNotFoundWhenStockDoesNotExist() {
        when(bankStockRepository.findByNameForUpdate("missing"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> tradingService.execute("wallet1", "missing", OperationType.BUY))
                .isInstanceOf(NotFoundDomainException.class);

        verifyNoInteractions(walletRepository, auditLogRepository);
    }

    @Test
    void shouldRejectBuyWhenBankHasNoStockAndNotAudit() {
        when(bankStockRepository.findByNameForUpdate("stock1"))
                .thenReturn(Optional.of(new StockItem("stock1", 0)));

        assertThatThrownBy(() -> tradingService.execute("wallet1", "stock1", OperationType.BUY))
                .isInstanceOf(BadRequestDomainException.class)
                .hasMessageContaining("No stock available in bank");

        verify(walletRepository, never()).createIfAbsent("wallet1");
        verify(auditLogRepository, never()).append(OperationType.BUY, "wallet1", "stock1");
    }

    @Test
    void shouldRejectSellWhenWalletHasNoStockAndNotAudit() {
        when(bankStockRepository.findByNameForUpdate("stock1"))
                .thenReturn(Optional.of(new StockItem("stock1", 10)));
        when(walletRepository.findStockQuantityForUpdate("wallet1", "stock1"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> tradingService.execute("wallet1", "stock1", OperationType.SELL))
                .isInstanceOf(BadRequestDomainException.class)
                .hasMessageContaining("No stock available in wallet");

        verify(walletRepository).createIfAbsent("wallet1");
        verify(auditLogRepository, never()).append(OperationType.SELL, "wallet1", "stock1");
    }

}
