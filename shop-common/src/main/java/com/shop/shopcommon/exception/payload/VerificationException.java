package com.shop.apiservice.exception.payload;

public class VerificationException extends RuntimeException {
    public VerificationException(String message) {
        super(message);
    }
}