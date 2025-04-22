package com.bank.transfer.config;


import com.bank.transfer.dto.AccountTransferDto;
import com.bank.transfer.dto.AntiFraudTransferDto;
import com.bank.transfer.dto.AuditDto;
import com.bank.transfer.dto.CardTransferDto;
import com.bank.transfer.dto.PhoneTransferDto;
import com.bank.transfer.properties.CustomKafkaProperties;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;

import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableKafka
@RequiredArgsConstructor
@EnableConfigurationProperties(CustomKafkaProperties.class)
public class KafkaConsumerConfig {

    private final CustomKafkaProperties customKafkaProperties;

    private <T> ConsumerFactory<String, T> createConsumerFactory(Class<T> dtoClass) {

        JsonDeserializer<T> jsonDeserializer = new JsonDeserializer<>(dtoClass);
        jsonDeserializer.addTrustedPackages(customKafkaProperties.getTrustedPackages());
        Map<String, Object> config = new HashMap<>();
        config.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, customKafkaProperties.getBootstrapServers());
        config.put(ConsumerConfig.GROUP_ID_CONFIG, customKafkaProperties.getGroupId());
        config.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        config.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class);
        config.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, customKafkaProperties.getAutoOffsetReset());

        return new DefaultKafkaConsumerFactory<>(config, new StringDeserializer(), jsonDeserializer);
    }

    private <T> ConcurrentKafkaListenerContainerFactory<String, T> createKafkaListenerFactory(ConsumerFactory<String, T> factory) {
        ConcurrentKafkaListenerContainerFactory<String, T> listenerContainerFactory =
                new ConcurrentKafkaListenerContainerFactory<>();
        listenerContainerFactory.setConsumerFactory(factory);
        return listenerContainerFactory;
    }

    private <T> ConcurrentKafkaListenerContainerFactory<String, T> createListenerFactoryForDto(Class<T> dtoClass) {
        ConsumerFactory<String, T> consumerFactory = createConsumerFactory(dtoClass);
        return createKafkaListenerFactory(consumerFactory);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, AccountTransferDto> factoryAccount() {
        return createListenerFactoryForDto(AccountTransferDto.class);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, CardTransferDto> factoryCard() {
        return createListenerFactoryForDto(CardTransferDto.class);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, PhoneTransferDto> factoryPhone() {
        return createListenerFactoryForDto(PhoneTransferDto.class);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, AuditDto> factoryAudit() {
        return createListenerFactoryForDto(AuditDto.class);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, AntiFraudTransferDto> factoryAntiFraud() {
        return createListenerFactoryForDto(AntiFraudTransferDto.class);
    }
}