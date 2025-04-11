package com.bank.authorization.util;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SpringSecurityConfig {

    private final JwtTokenFilter jwtTokenFilter;

    public SpringSecurityConfig(JwtTokenFilter jwtTokenFilter) {
        this.jwtTokenFilter = jwtTokenFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // CSRF не нужен
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll()); // Разрешаем все HTTP-запросы без авторизации
        return http.build();
    }
}

