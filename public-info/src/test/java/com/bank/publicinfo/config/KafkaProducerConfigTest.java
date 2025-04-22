package com.bank.publicinfo.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(MockitoExtension.class)
class KafkaProducerConfigTest {

    @Test
    void producerFactory_and_kafkaTemplate_beans_created() {
        KafkaProducerConfig config = new KafkaProducerConfig();
        ReflectionTestUtils.setField(config, "bootstrapAddress", "localhost:9092");
        ProducerFactory<String, Object> factory = config.producerFactory();
        assertNotNull(factory);
        KafkaTemplate<String, Object> template = config.kafkaTemplate();
        assertNotNull(template);
    }
}
