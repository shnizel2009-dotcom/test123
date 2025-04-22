package com.bank.authorization.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.header.Header;
import org.apache.kafka.common.header.Headers;
import org.springframework.stereotype.Component;

import static com.bank.authorization.kafkaConfig.KafkaSenderService.BEARER;
import static com.bank.authorization.util.JwtTokenFilter.AUTHORIZATION_HEADER;

@Slf4j
@Component
public class JwtTokenExtractor {

    public  String extractTokenFromHeaders(Headers headers) {
        log.debug("Начинаем извлечение токена из заголовков ");
        Header header = headers.lastHeader(AUTHORIZATION_HEADER);
        if (header != null) {
            String token = new String(header.value());
            if (token.startsWith(BEARER)) {
                log.info("Токен извлечен");
                return token.substring(7);
            }
        }
        log.error("Произошла ошибка при извлечении токена из заголовка ");
        return null;
    }
}
