package com.bank.antifraud.controller;

import com.bank.antifraud.exception.CustomMethodNotAllowedException;
import com.bank.antifraud.exception.ValidationException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test")
public class TestController {

    @GetMapping("/validation")
    public void testValidation() {
        throw new ValidationException("Validation failed");
    }

    @GetMapping("/illegal-state")
    public void testIllegalState() {
        throw new IllegalStateException("Illegal state occurred");
    }

    @GetMapping("/access-denied")
    public void testAccessDenied() throws Exception {
        throw new java.nio.file.AccessDeniedException("Access denied");
    }

    @PostMapping("/method-not-allowed")
    public void testMethodNotAllowed() {
        throw new CustomMethodNotAllowedException("Method is not allowed");
    }

    @GetMapping("/generic-error")
    public void testGenericError() {
        throw new RuntimeException("Unexpected error");
    }

    @GetMapping("/validation-with-cause")
    public void testValidationWithCause() {
        Throwable cause = new RuntimeException("Underlying problem");
        throw new ValidationException("Validation with cause", cause);
    }
}
