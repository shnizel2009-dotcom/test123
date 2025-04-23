package com.bank.history.configs;

import com.bank.history.DTO.ErrorResponseDto;
import com.bank.history.DTO.HistoryDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = KafkaProducerConfig.class)
@ActiveProfiles("test")
class KafkaProducerConfigTest {
    @Autowired
    private KafkaProducerConfig kafkaProducerConfig;

    @Test
    void producerFactoryBeanCreated() {
        final ProducerFactory<String, HistoryDto> factory = kafkaProducerConfig.producerFactory();
        assertThat(factory).isNotNull();
    }

    @Test
    void errorResponseProducerFactoryBeanCreated() {
        final ProducerFactory<String, ErrorResponseDto> factory = kafkaProducerConfig.errorResponseProducerFactory();
        assertThat(factory).isNotNull();
    }

    @Test
    void kafkaTemplateBeanCreated() {
        final KafkaTemplate<String, HistoryDto> template = kafkaProducerConfig.kafkaTemplate();
        assertThat(template).isNotNull();
    }

    @Test
    void errorResponseKafkaTemplateBeanCreated() {
        final KafkaTemplate<String, ErrorResponseDto> template = kafkaProducerConfig.errorResponseKafkaTemplate();
        assertThat(template).isNotNull();
    }
}
