package com.bank.history.configs;

import org.apache.kafka.clients.admin.NewTopic;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = KafkaTopicConfig.class)
@ActiveProfiles("test")
class KafkaTopicConfigTest {
    @Autowired
    private KafkaTopicConfig kafkaTopicConfig;

    @Test
    void auditHistoryTopicBeanCreated() {
        final NewTopic topic = kafkaTopicConfig.auditHistoryTopic();
        assertThat(topic).isNotNull();
    }

    @Test
    void auditHistoryRequestTopicBeanCreated() {
        final NewTopic topic = kafkaTopicConfig.auditHistoryRequestTopic();
        assertThat(topic).isNotNull();
    }

    @Test
    void auditHistoryResponseTopicBeanCreated() {
        final NewTopic topic = kafkaTopicConfig.auditHistoryResponseTopic();
        assertThat(topic).isNotNull();
    }

    @Test
    void auditHistoryErrorsTopicBeanCreated() {
        final NewTopic topic = kafkaTopicConfig.auditHistoryErrorsTopic();
        assertThat(topic).isNotNull();
    }
}
