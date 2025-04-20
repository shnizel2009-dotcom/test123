package com.bank.authorization.configuration;

import com.bank.authorization.dto.UserDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Slf4j
@Configuration
public class Config {
    private static final String DLT_SUFFIX = ".DLT";

    @Bean
    public DeadLetterPublishingRecoverer deadLetterPublishingRecoverer
            (KafkaTemplate<String, UserDto> kafkaTemplate) {
        return new DeadLetterPublishingRecoverer
                (kafkaTemplate, (record, exception) -> {
                    log.info("Сообщение с ошибкой отправляется в DLT-топик: Топик: {}, Offset: {}, Ошибка: {}",
                            record.topic()
                            , record.offset()
                            , exception.getMessage());
                    return new org.apache.kafka.common.TopicPartition
                            (record.topic() + DLT_SUFFIX, record.partition());
                });

    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, UserDto> userKafkaListenerContainerFactory(
            ConsumerFactory<String, UserDto> consumerFactory,
            DefaultErrorHandler errorHandler) {
        ConcurrentKafkaListenerContainerFactory<String, UserDto> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);
        factory.setCommonErrorHandler(errorHandler);
        return factory;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

}