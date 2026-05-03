package com.sfronc.stock_market.presentation;

import com.sfronc.stock_market.application.StockMapper;
import com.sfronc.stock_market.application.TradingService;
import com.sfronc.stock_market.application.WalletService;
import com.sfronc.stock_market.dto.TradeRequest;
import com.sfronc.stock_market.dto.WalletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Validated
public class WalletsController {
    private final TradingService tradingService;
    private final WalletService walletService;
    private final StockMapper stockMapper;

    public WalletsController(TradingService tradingService, WalletService walletService, StockMapper stockMapper) {
        this.tradingService = tradingService;
        this.walletService = walletService;
        this.stockMapper = stockMapper;
    }

    @PostMapping("/wallets/{wallet_id}/stocks/{stock_name}")
    public ResponseEntity<Void> executeTrade(
            @PathVariable("wallet_id") @NotBlank String walletId,
            @PathVariable("stock_name") @NotBlank String stockName,
            @Valid @RequestBody TradeRequest request
            ) {
        tradingService.execute(walletId, stockName, request.type());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/wallets/{wallet_id}")
    public WalletResponse getWallet(@PathVariable("wallet_id") @NotBlank String walletId) {
        return stockMapper.toWalletResponse(walletService.getWallet(walletId));
    }

    @GetMapping(value = "/wallets/{wallet_id}/stocks/{stock_name}", produces = MediaType.TEXT_PLAIN_VALUE)
    public String getWalletStockQuantity(
            @PathVariable("wallet_id") @NotBlank String walletId,
            @PathVariable("stock_name") @NotBlank String stockName
    ) {
        return Long.toString(walletService.getWalletStockQuantity(walletId, stockName));
    }
}
