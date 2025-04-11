package com.bank.authorization.util;

import com.bank.authorization.audit.AuthenticationService;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.header.Header;
import org.apache.kafka.common.header.Headers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class JwtTokenFilter  {

    private final JwtTokenGeneration tokenGeneration;
    private final AuthenticationService authenticationService;
    public static final String AUTHORIZATION_HEADER = "Authorization";

    @Autowired
    public JwtTokenFilter(JwtTokenGeneration tokenGeneration, AuthenticationService authenticationService) {
        this.tokenGeneration = tokenGeneration;
        this.authenticationService = authenticationService;
    }

    public String extractTokenFromHeaders(Headers headers) {
        Header header = headers.lastHeader(AUTHORIZATION_HEADER);
        if (header != null) {
            String token = new String(header.value());
            log.info("Токен до обрезания " + token);
            if (token.startsWith("Bearer")) {
                return token.substring(7);
            }
        }
        return null;
    }


    public boolean validateAndExtractToken(Headers headers) {
        log.info("Начинаем процесс валидации и извлечения токена из заголовков.");
        String token = extractTokenFromHeaders(headers);

        if (token != null) {
            log.info("Токен извлечен: {}", token);
            try {
                Long profileId = Long.parseLong(tokenGeneration.extractProfId(token));
                log.info("Извлечён profileId: {}", profileId);
            } catch (NumberFormatException e) {
                log.error("Ошибка при извлечении profileId из токена: {}", e.getMessage());
                return false;
            }
            boolean isTokenValid = tokenGeneration.validateToken(token, Long.parseLong(tokenGeneration.extractProfId(token)));

            if (isTokenValid) {
                log.info("Токен прошёл валидацию ");
                authenticationService.authenticateWithToken(token);
                return true;
            } else {
                log.error("JWT токен не прошёл валидацию.");
                return false;
            }
        }
        log.error("JWT токен отсутствует или некорректен!");
        return false;
    }

}
