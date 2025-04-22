package com.bank.publicinfo.kafka.producers;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class CertificateKafkaProducerTest {

    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;

    @InjectMocks
    private CertificateKafkaProducer producer;

    @Test
    void sendMessage_delegatesToKafkaTemplate() {
        String topic = "test-topic";
        Object payload = "test-payload";

        producer.sendMessage(topic, payload);

        verify(kafkaTemplate, times(1)).send(topic, payload);
    }
}
