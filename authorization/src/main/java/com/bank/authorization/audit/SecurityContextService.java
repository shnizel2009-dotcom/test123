package com.bank.authorization.audit;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class SecurityContextService {

    public  String getTokenFromSecurityContext() {
        org.springframework.security.core.Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication.getPrincipal() != null) {
            log.info("Данные для заполнения аудита извлечены");
            return (String) authentication.getPrincipal();
        }
        log.error("Пользователь не аутентифицирован ");
        return null;
    }

}
