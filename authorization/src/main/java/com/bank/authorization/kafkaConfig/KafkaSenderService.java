package com.bank.authorization.kafkaConfig;

import com.bank.authorization.dto.UserDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import static com.bank.authorization.util.JwtTokenFilter.AUTHORIZATION_HEADER;

@RequiredArgsConstructor
@Slf4j
@Service
public class KafkaSenderService {

    public static final String BEARER = "Bearer ";

    private final KafkaTemplate<String, UserDto> kafkaTemplate;

    public void sendWithToken(UserDto userDto, String topic, String jwtToken) {
        log.info("Отправляем токен в Kafka: {}", jwtToken);

        try {
            kafkaTemplate.send(MessageBuilder
                            .withPayload(userDto)
                            .setHeader(KafkaHeaders.TOPIC, topic)
                            .setHeader(AUTHORIZATION_HEADER, BEARER + jwtToken)
                            .build())
                    .get();

            log.info("Сообщение успешно отправлено в Kafka.");
        } catch (Exception e) {
            log.error("Ошибка при отправке сообщения в Kafka: ", e);
            throw new RuntimeException("Ошибка отправки в Kafka", e);
        }
    }
}
