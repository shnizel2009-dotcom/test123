package com.bank.authorization.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class SecurityContextService {

    public String getTokenFromSecurityContext() {
        org.springframework.security.core.Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() != null) {
            log.info("Данные для заполнения аудита извлечены");
            if (authentication.getPrincipal() instanceof String) {
                return (String) authentication.getPrincipal();
            }
        }
        log.error("При извлечении данных из токена произошла ошибка");
        throw  new RuntimeException("Не удалось получить токен ");
    }
}
