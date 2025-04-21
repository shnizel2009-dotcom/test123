package com.bank.history.Kafka_Listeners;

import com.bank.history.DTO.HistoryDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.kafka.core.KafkaTemplate;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;


class HistoryKafkaProducerTest {

    @Mock
    private KafkaTemplate<String, HistoryDto> kafkaTemplate;

    @InjectMocks
    private HistoryKafkaProducer historyKafkaProducer;

    private final String topic = "test-topic";

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        try {
            final var field = HistoryKafkaProducer.class.getDeclaredField("auditHistoryResponseTopic");
            field.setAccessible(true);
            field.set(historyKafkaProducer, topic);
        } catch (Exception e) {
            throw new RuntimeException("Не удалось установить значение топика", e);
        }
    }

    @Test
    void sendHistoryResponseShouldSendToKafkaTemplate() {
        final String requestId = "12345";
        final HistoryDto dto = new HistoryDto();
        dto.setId(1L);
        historyKafkaProducer.sendHistoryResponse(requestId, dto);
        verify(kafkaTemplate, times(1)).send(topic, requestId, dto);
    }
}
