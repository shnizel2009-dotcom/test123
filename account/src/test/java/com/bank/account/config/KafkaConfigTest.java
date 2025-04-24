package com.bank.account.config;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(MockitoExtension.class)
class KafkaConfigTest {

    private KafkaConfig kafkaConfig;

    private static final String LOCALHOST = "localhost:9092";

    private static final String GROUP_ID = "account-group";

    @BeforeEach
    void setUp() {
        kafkaConfig = new KafkaConfig(LOCALHOST);
    }

    @Test
    void producerFactory() {
        final ProducerFactory<String, Object> factory = kafkaConfig.producerFactory();
        final Map<String, Object> config = factory.getConfigurationProperties();
        assertEquals(LOCALHOST, config.get(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG));
        assertEquals(org.apache.kafka.common.serialization.StringSerializer.class,
                config.get(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG));
    }

    @Test
    void consumerFactory() {
        final ConsumerFactory<String, Object> factory = kafkaConfig.consumerFactory();
        final Map<String, Object> config = factory.getConfigurationProperties();
        assertEquals(LOCALHOST, config.get(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG));
        assertEquals(GROUP_ID, config.get(ConsumerConfig.GROUP_ID_CONFIG));
    }

    @Test
    void kafkaTemplate() {
        final KafkaTemplate<String, Object> template = kafkaConfig.kafkaTemplate();
        assertNotNull(template);
    }

    @Test
    void kafkaListener() {
        final ConcurrentKafkaListenerContainerFactory<String, Object> factory =
                kafkaConfig.kafkaListenerContainerFactory();
        assertNotNull(factory);
        assertNotNull(factory.getConsumerFactory());
    }
}
