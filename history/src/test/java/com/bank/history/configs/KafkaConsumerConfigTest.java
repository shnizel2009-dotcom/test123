package com.bank.history.configs;

import com.bank.history.DTO.HistoryDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = KafkaConsumerConfig.class)
@ActiveProfiles("test")
class KafkaConsumerConfigTest {
    @Autowired
    private KafkaConsumerConfig kafkaConsumerConfig;
    @Test
    void consumerFactoryBeanCreated() {
        final ConsumerFactory<String, HistoryDto> factory = kafkaConsumerConfig.consumerFactory();
        assertThat(factory).isNotNull();
    }
    @Test
    void kafkaListenerContainerFactoryBeanCreated() {
        final ConcurrentKafkaListenerContainerFactory<String, HistoryDto> factory =
                kafkaConsumerConfig.kafkaListenerContainerFactory();
        assertThat(factory).isNotNull();
    }
}
