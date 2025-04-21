package com.bank.history.Exceptions;

import com.bank.history.DTO.ErrorResponseDto;
import com.bank.history.configs.KafkaTopicConfig;
import org.apache.kafka.clients.consumer.Consumer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.ListenerExecutionFailedException;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.GenericMessage;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ValidationException;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {

    @Mock
    private KafkaTemplate<String, ErrorResponseDto> kafkaTemplate;

    @Mock
    private KafkaTopicConfig kafkaTopicConfig;

    @InjectMocks
    private GlobalExceptionHandler globalExceptionHandlerTest;

    @Captor
    private ArgumentCaptor<ErrorResponseDto> errorCaptor;

    @Value("${spring.kafka.topics.audit-history-errors}")
    private String errorsTopic;

    @BeforeEach
    void setUp() {
        when(kafkaTopicConfig.getAuditHistoryErrorsTopic()).thenReturn(errorsTopic);
    }

    private void testExceptionHandling(Throwable ex, String expectedType) {
        final Message<String> message = new GenericMessage<>("test");
        final ListenerExecutionFailedException kafkaException = new ListenerExecutionFailedException("Failed", ex);

        final Consumer<?, ?> consumer = mock(Consumer.class);

        globalExceptionHandlerTest.handleError(message, kafkaException, consumer);

        verify(kafkaTemplate).send(eq(errorsTopic), anyString(), errorCaptor.capture());
        final ErrorResponseDto sent = errorCaptor.getValue();
        assert sent.getErrorType().equals(expectedType);
        assert sent.getMessage().equals(ex.getMessage());
        assertNotNull(sent.getTimestamp());
        assertNotNull(sent.getRequestId());

    }

    @Test
    void handleEntityNotFoundException() {
        testExceptionHandling(new EntityNotFoundException("not found"), "EntityNotFound");
    }

    @Test
    void handleValidationException() {
        testExceptionHandling(new ValidationException("invalid"), "ValidationError");
    }

    @Test
    void handleProcessingException() {
        testExceptionHandling(new MessageProcessingException("processing failed"), "ProcessingError");
    }

    @Test
    void handleGeneralException() {
        testExceptionHandling(new RuntimeException("unknown error"), "GeneralError");
    }
}
