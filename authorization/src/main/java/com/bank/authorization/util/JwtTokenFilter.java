package com.bank.authorization.util;

import com.bank.authorization.entity.Role;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.header.Headers;
import org.springframework.stereotype.Component;


@RequiredArgsConstructor
@Slf4j
@Component
public class JwtTokenFilter {
    private final JwtTokenExtractor jwtTokenExtractor;
    private final SecurityContextConfigurer securityContextConfigurer;
    private final JwtTokenGeneration tokenGeneration;
    public static final String AUTHORIZATION_HEADER = "Authorization";


    public boolean validateAndExtractToken(Headers headers) {
        log.debug("Начинаем процесс валидации");
        String token = jwtTokenExtractor.extractTokenFromHeaders(headers);

        if (token == null) {
            log.error("JWT токен отсутствует или некорректен!");
            return false;
        }
        log.info("Токен извлечен: {}", token);
        long profileId;
        try {
            profileId = Long.parseLong(tokenGeneration.extractProfId(token));
            log.info("Извлечён profileId: {}", profileId);
        } catch (NumberFormatException e) {
            log.error("Ошибка при извлечении profileId из токена: {}", e.getMessage());
            return false;
        }

        return securityContextConfigurer.installingAuthorization(token, profileId);
    }


    public boolean roleAuth(Headers headers) {
        Role role = tokenGeneration.extractUserRole(jwtTokenExtractor.extractTokenFromHeaders(headers));
        if (!(role == null) && role.equals(Role.ADMIN)) {
            log.info("Права Администратора предоставлены ");
            return true;
        } else {
            log.info("Ошибка - у вас нет доступа!");
            return false;
        }
    }
}