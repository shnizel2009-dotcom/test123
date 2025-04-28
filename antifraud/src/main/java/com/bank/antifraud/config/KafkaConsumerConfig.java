package com.bank.antifraud.config;

import com.bank.antifraud.config.properties.AntifraudKafkaProperties;
import com.bank.antifraud.dto.AuditDto;
import com.bank.antifraud.dto.TransferAntiFraudDto;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import java.util.HashMap;
import java.util.Map;

@Configuration
@RequiredArgsConstructor
@EnableConfigurationProperties(AntifraudKafkaProperties.class)
public class KafkaConsumerConfig {

    private final AntifraudKafkaProperties kafkaProperties;

    @Bean
    public ConsumerFactory<String, TransferAntiFraudDto> transferAntifraudConsumerFactory() {
        return  createConsumerFactory(TransferAntiFraudDto.class);
    }

    @Bean
    public ConsumerFactory<String, AuditDto> auditConsumerFactory() {
        return createConsumerFactory(AuditDto.class);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, TransferAntiFraudDto> kafkaListenerContainerFactory() {
        return createConcurrentKafkaListenerContainerFactory(TransferAntiFraudDto.class);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, AuditDto> auditKafkaListenerContainerFactory() {
        return createConcurrentKafkaListenerContainerFactory(AuditDto.class);
    }

    private <V> ConsumerFactory<String, V> createConsumerFactory(Class<V> vClass) {
        final Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaProperties.getBootstrapServers());
        props.put(ConsumerConfig.GROUP_ID_CONFIG, kafkaProperties.getGroupIdConfig());
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class);
        final JsonDeserializer<V> deserializer = new JsonDeserializer<>(vClass);
        deserializer.addTrustedPackages(kafkaProperties.getTrustedPackages());
        deserializer.setRemoveTypeHeaders(false);
        return new DefaultKafkaConsumerFactory<>(props, new StringDeserializer(), deserializer);
    }

    private <V> ConcurrentKafkaListenerContainerFactory<String, V>
            createConcurrentKafkaListenerContainerFactory(Class<V> valueType) {
        final ConcurrentKafkaListenerContainerFactory<String, V> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(createConsumerFactory(valueType));
        return factory;
    }
}
