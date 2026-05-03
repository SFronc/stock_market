package com.sfronc.stock_market.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;

public enum OperationType {
    BUY("buy"),
    SELL("sell");

    private final String wireValue;

    OperationType(String wireValue) {
        this.wireValue = wireValue;
    }

    @JsonValue
    public String getWireValue() {
        return wireValue;
    }

    @JsonCreator
    public static OperationType fromWireValue(String wireValue) {
        return Arrays.stream(values())
                .filter(operationType -> operationType.getWireValue().equals(wireValue))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported OperationType: " + wireValue));
    }
}
