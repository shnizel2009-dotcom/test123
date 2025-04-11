package com.bank.authorization.audit;

import com.bank.authorization.util.JwtTokenGeneration;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Slf4j
@Service
public class  AuthenticationService {


    private final JwtTokenGeneration jwtTokenGeneration;

    @Autowired
    public AuthenticationService(JwtTokenGeneration jwtTokenGeneration) {
        this.jwtTokenGeneration = jwtTokenGeneration;

    }

    public void authenticateWithToken(String token) {
        String profileId = jwtTokenGeneration.extractProfId(token);
        log.info("Извлеченный айди для аутентификации  = {}", profileId);
        Authentication authentication = new UsernamePasswordAuthenticationToken(profileId, null, Collections.emptyList());
        SecurityContextHolder.getContext().setAuthentication(authentication);
        log.info("Аутентификация установлена в SecurityContextHolder.");
    }
}
