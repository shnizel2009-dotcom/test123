package com.bank.authorization.kafkaConfig;

import com.bank.authorization.util.JwtTokenFilter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.header.Headers;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class KafkaEventHandler {

    private static final String TOKEN_VALIDATION_FAILED = "JWT токен невалиден, запрос отклонен.";
    private static final String NO_RIGHTS = "Недостаточно прав для выполнения операции.";


    private final JwtTokenFilter jwtTokenFilter;


    public boolean isAuthorizedKafka(Headers headers) {

        if (!jwtTokenFilter.validateAndExtractToken(headers)) {
            log.error(TOKEN_VALIDATION_FAILED);
            return false;
        } else if (!jwtTokenFilter.roleAuth(headers)) {
            log.error(NO_RIGHTS);
            return false;
        } else {
            return true;
        }
    }


    public void kafkaError(Exception e) {
        log.error("Ошибка при обработке Kafka-сообщения: {}", e.getMessage(), e);
        throw new RuntimeException("Ошибка Kafka-сообщения", e);
    }
}