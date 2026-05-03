package com.sfronc.stock_market.presentation;

import com.sfronc.stock_market.application.BankService;
import com.sfronc.stock_market.application.StockMapper;
import com.sfronc.stock_market.domain.StockItem;
import com.sfronc.stock_market.dto.StockRequest;
import com.sfronc.stock_market.dto.StockResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class StocksController {
    private final BankService bankService;
    private final StockMapper stockMapper;

    public StocksController(BankService bankService, StockMapper stockMapper) {
        this.bankService = bankService;
        this.stockMapper = stockMapper;
    }

    @GetMapping("/stocks")
    public StockResponse getStock() {
        return new StockResponse(stockMapper.toStockDtoList(bankService.getStocks()));
    }

    @PostMapping("/stocks")
    public ResponseEntity<Void> replaceStocks(@Valid @RequestBody StockRequest request) {
        List<StockItem> stocks = request.stocks().stream()
                .map(stockMapper::toDomain)
                .toList();

        bankService.replaceStocks(stocks);

        return ResponseEntity.ok().build();
    }
}
