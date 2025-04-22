package com.bank.authorization.util;


import com.bank.authorization.dto.UserDto;
import com.bank.authorization.entity.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;

@Slf4j
@Component
@Getter
@Setter
public class JwtTokenGeneration {

    private static final long EXPIRATION_SECONDS = 3600L;

    @Value("${jwt.secret-key}")
    private String secretKey;

    private SecretKey key;

    @PostConstruct
    public void init() {
        this.key = Keys.hmacShaKeyFor(secretKey.getBytes());
    }

    public String generationToken(UserDto userDto) {
        return Jwts.builder()
                .subject(userDto.getProfileId().toString())
                .claim("role", userDto.getRoles().name())
                .claim("profileID", userDto.getProfileId())
                .issuedAt(Date.from(Instant.now()))
                .expiration(Date.from(
                        Instant.now().plusSeconds(EXPIRATION_SECONDS)))
                .signWith(key)
                .compact();
    }

    public Role extractUserRole(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        String roleName = claims.get("role", String.class);
        return Role.valueOf(roleName);
    }

    public String extractProfId(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    private  <T> T extractClaim(String token, ClaimsResolver<T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.resolve(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public boolean validateToken(String token, Long profileId) {
        try {
            Claims claims = extractAllClaims(token);

            if (claims == null || claims.isEmpty()) {
                log.error("Claims из токена пусты или отсутствуют");
                return false;
            }

            Object profileIdClaim = claims.get("profileID");
            if (!(profileIdClaim instanceof Number)) {
                log.error("Claim profileID имеет некорректный тип: {}", profileIdClaim != null ? profileIdClaim.getClass().getSimpleName() : "null");
                return false;
            }

            Long extractedProfileId = ((Number) profileIdClaim).longValue();

            boolean isValid = profileId.equals(extractedProfileId) && !isTokenExpired(token);
            if (!isValid) {
                log.warn("Токен не прошёл проверку: либо истёк, либо profileId не совпадает");
            }

            return isValid;

        } catch (Exception e) {
            log.error("Ошибка при верификации токена: {}", e.getMessage(), e);
            return false;
        }
    }

    @FunctionalInterface
    public interface ClaimsResolver<T> {
        T resolve(Claims claims);
    }
}



