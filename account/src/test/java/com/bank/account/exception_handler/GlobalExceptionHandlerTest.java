package com.bank.account.exception_handler;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {

    @InjectMocks
    private GlobalExceptionHandler exceptionHandler;

    @Test
    void handleEntityNotFoundException() {
        final String message = "Test not found";
        final ResponseEntity<String> response =
                exceptionHandler.handleEntityNotFoundException(new EntityNotFoundException(message));
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals(message, response.getBody());
        assertNotNull(response.getBody());
    }

    @Test
    void handleIllegalArgumentException() {
        final String message = "Invalid argument";
        final ResponseEntity<String> response =
                exceptionHandler.handleIllegalArgumentException(new IllegalArgumentException(message));
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(message, response.getBody());
        assertNotNull(response.getBody());
    }

    @Test
    void handleGenericException() {
        final ResponseEntity<String> response =
                exceptionHandler.handleGenericException(new Exception("Test error"));
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Произошла неожиданная ошибка. Пожалуйста, попробуйте позже.", response.getBody());
        assertNotNull(response.getBody());
    }
}
