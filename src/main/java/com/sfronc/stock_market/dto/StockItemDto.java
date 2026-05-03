package com.sfronc.stock_market.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record StockItemDto(
        @NotBlank String name,
        @NotNull @PositiveOrZero Long quantity
) {
}
