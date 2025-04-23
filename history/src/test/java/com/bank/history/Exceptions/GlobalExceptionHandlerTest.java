package com.bank.history.Exceptions;

import com.bank.history.DTO.ErrorResponseDto;
import com.bank.history.configs.KafkaTopicConfig;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ValidationException;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.MockConsumer;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.GenericMessage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@SpringBootTest
class GlobalExceptionHandlerTest {
@Autowired
    private GlobalExceptionHandler handler;
@Autowired
    private KafkaTopicConfig kafkaTopicConfig;

    @MockBean
    private KafkaTemplate<String, ErrorResponseDto> kafkaTemplate;

    private Consumer<?, ?> consumer;


    @BeforeEach
    void setUp() {
        consumer = new MockConsumer<>(null);
        ((MockConsumer<?, ?>) consumer).assign(
                java.util.Collections.singletonList(new TopicPartition("fake-topic", 0))
        );
    }

    private void testException(Throwable ex, String expectedType) {
        Message<String> message = new GenericMessage<>("test");
        var kafkaEx = new org.springframework.kafka.listener.ListenerExecutionFailedException("fail", ex);

        handler.handleError(message, kafkaEx, consumer);

        ArgumentCaptor<ErrorResponseDto> captor = ArgumentCaptor.forClass(ErrorResponseDto.class);
        verify(kafkaTemplate, times(1)).send(
                eq(kafkaTopicConfig.getAuditHistoryErrorsTopic()),
                anyString(),
                captor.capture()
        );

        ErrorResponseDto dto = captor.getValue();
        assertThat(dto).isNotNull();
        assertThat(dto.getErrorType()).isEqualTo(expectedType);
        assertThat(dto.getMessage()).isEqualTo(ex.getMessage());
        assertThat(dto.getTimestamp()).isNotNull();
        assertThat(dto.getRequestId()).isNotNull();
    }

    @Test
    void testEntityNotFound() {
        testException(new EntityNotFoundException("not found"), "EntityNotFound");
    }

    @Test
    void testValidationError() {
        testException(new ValidationException("bad"), "ValidationError");
    }

    @Test
    void testProcessingError() {
        testException(new MessageProcessingException("processing"), "ProcessingError");
    }

    @Test
    void testGenericError() {
        testException(new RuntimeException("unexpected"), "GeneralError");
    }
}
