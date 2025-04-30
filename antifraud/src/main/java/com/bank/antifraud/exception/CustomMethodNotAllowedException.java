package com.bank.antifraud.exception;

public class CustomMethodNotAllowedException extends RuntimeException {
    public CustomMethodNotAllowedException(String message) {
        super(message);
    }
}
