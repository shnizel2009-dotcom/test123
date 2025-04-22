package com.bank.authorization.util;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Collections;

@RequiredArgsConstructor
@Slf4j
@Service
public class AuthenticationService {


    private final JwtTokenGeneration jwtTokenGeneration;

    public void authenticateWithToken(String token) {
        String profileId = jwtTokenGeneration.extractProfId(token);
        log.info("Извлеченный айди для аутентификации  = {}", profileId);
        org.springframework.security.core.Authentication authentication = new UsernamePasswordAuthenticationToken(profileId, null, Collections.emptyList());
        SecurityContextHolder.getContext().setAuthentication(authentication);
        log.info("Аутентификация установлена в SecurityContextHolder.");
    }

}
