package com.bank.authorization.kafkaConfig;

import com.bank.authorization.dto.UserDto;
import com.bank.authorization.exception.KafkaSendException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.KafkaException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.kafka.support.SendResult;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

import static com.bank.authorization.util.JwtTokenFilter.AUTHORIZATION_HEADER;

@RequiredArgsConstructor
@Slf4j
@Service
public class KafkaSenderService {

    public static final String BEARER = "Bearer ";

    private final KafkaTemplate<String, UserDto> kafkaTemplate;

    public void sendWithToken(UserDto userDto, String topic, String jwtToken) {
        log.info("Отправляем токен в Kafka: {}", jwtToken);

        CompletableFuture<SendResult<String, UserDto>> future = kafkaTemplate.send(
                MessageBuilder.withPayload(userDto)
                        .setHeader(KafkaHeaders.TOPIC, topic)
                        .setHeader(AUTHORIZATION_HEADER, BEARER + jwtToken)
                        .build()
        );

        future.thenAccept(result -> {
            log.info("Сообщение успешно отправлено в Kafka. Результат: {}", result);
        }).exceptionally(ex -> {
            log.error("При отправке сообщения в Kafka произошла ошибка ", ex);
            throw new KafkaSendException(ex);
        });
    }}