package com.sfronc.stock_market.domain;

public class NotFoundDomainException extends DomainException {
    public NotFoundDomainException(String message) {
        super(message);
    }
}
