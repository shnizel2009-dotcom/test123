package com.bank.publicinfo.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(MockitoExtension.class)
class KafkaConsumerConfigTest {

    @Test
    void consumerFactory_and_listenerFactories_created() {
        KafkaConsumerConfig config = new KafkaConsumerConfig();
        ReflectionTestUtils.setField(config, "bootstrapAddress", "localhost:9092");
        ConsumerFactory<String, Object> factory = config.consumerFactory();
        assertNotNull(factory);
        assertNotNull(config.atmKafkaListenerContainerFactory());
        assertNotNull(config.bankKafkaListenerContainerFactory());
        assertNotNull(config.branchKafkaListenerContainerFactory());
        assertNotNull(config.certificateKafkaListenerContainerFactory());
        assertNotNull(config.licenseKafkaListenerContainerFactory());
    }
}
