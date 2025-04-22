package com.bank.authorization.util;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Slf4j
@Component
public class SecurityContextConfigurer {
    private final AuthenticationService authenticationService;
    private final  JwtTokenGeneration tokenGeneration;

    public boolean installingAuthorization(String token, Long profileid) {

        boolean isTokenValid = tokenGeneration.validateToken(token, profileid);

        if (isTokenValid) {
            log.info("Токен прошёл валидацию, аутентификация установлена ");
            authenticationService.authenticateWithToken(token);
            return true;
        } else {
            log.error("JWT токен не прошёл валидацию, аутентификация не установлена.");
            return false;
        }
    }
}
