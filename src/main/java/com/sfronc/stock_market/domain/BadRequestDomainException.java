package com.sfronc.stock_market.domain;

public class BadRequestDomainException extends DomainException {
    public BadRequestDomainException(String message) {
        super(message);
    }
}
