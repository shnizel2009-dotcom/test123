package com.bank.authorization.audit;

import com.bank.authorization.dto.AuditDto;
import com.bank.authorization.dto.UserDto;
import com.bank.authorization.entity.User;
import com.bank.authorization.repository.UserRepository;
import com.bank.authorization.services.AuditService;
import com.bank.authorization.util.AuthenticationService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.Optional;

@RequiredArgsConstructor
@Slf4j
@Aspect
@Component

public class AuditAspect {

    private static final ThreadLocal<User> oldUserHolder = new ThreadLocal<>();

    private final AuditService auditService;
    private final UserRepository userRepository;
    private final AuthenticationService authenticationService;
    private final  ObjectMapper objectMapper;


    @AfterReturning("execution(* com.bank.authorization.services.UserServiceImpl.createUser(..))")
    public void logCreateAudit(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        UserDto userDto = (UserDto) args[0];
        Long profileId = userDto.getProfileId();
        String entityType = joinPoint.getSignature().getDeclaringType().getSimpleName();
        String operationType = joinPoint.getSignature().getName();
        OffsetDateTime createdAt = OffsetDateTime.now();
        OffsetDateTime modifiedAt = OffsetDateTime.now();
        String newEntityJson = "";
        String entityJson = "";

        AuditDto auditDto = new AuditDto();
        auditDto.setEntityType(entityType);
        auditDto.setOperationType(operationType);
        auditDto.setCreatedBy(authenticationService.getTokenFromSecurityContext());
        auditDto.setModifiedBy(authenticationService.getTokenFromSecurityContext());
        auditDto.setCreatedAt(createdAt);
        auditDto.setModifiedAt(modifiedAt);
        auditDto.setNewEntityJson(newEntityJson);
        auditDto.setEntityJson(entityJson);
        log.info(">>> Аудит: метод createUser успешно выполнен для profileId:" + profileId + " entityType:" + entityType + " operationType:" + operationType);
        try {
            auditService.audit(auditDto);
        } catch (Exception e) {
            log.error(">>> Ошибка в auditService.audit: " + e.getMessage());
        }
    }

    @Before("execution(* com.bank.authorization.services.UserServiceImpl.updateUser(..))")
    public void saveOldUser(JoinPoint joinPoint) {
        Long profileId = (Long) joinPoint.getArgs()[0];
        userRepository.findByProfileId(profileId).ifPresent(user -> {
            try {
                String json = objectMapper.writeValueAsString(user);
                User deepCopy = objectMapper.readValue(json, User.class);
                oldUserHolder.set(deepCopy);
            } catch (JsonProcessingException e) {
                log.error("Ошибка при копировании пользователя: {}", e.getMessage());
            }
        });
    }


    @AfterReturning(
            pointcut = "execution(* com.bank.authorization.services.UserServiceImpl.updateUser(..))",
            returning = "result"
    )
    public void logUpdateAudit(JoinPoint joinPoint, Object result) {
        try {
            Long profileId = (Long) joinPoint.getArgs()[0];
            UserDto updatedUserDto = (UserDto) result;

            User oldUser = oldUserHolder.get();
            oldUserHolder.remove();

            String oldJson = "";
            if (oldUser != null) {
                try {
                    oldJson = objectMapper.writeValueAsString(oldUser);
                } catch (JsonProcessingException e) {
                    log.error("Ошибка сериализации старого пользователя: {}", e.getMessage());
                }
            }

            String newJson = "";
            try {
                newJson = objectMapper.writeValueAsString(updatedUserDto);
            } catch (JsonProcessingException e) {
                log.error("Ошибка сериализации нового пользователя: {}", e.getMessage());
            }

            AuditDto auditDto = new AuditDto();
            auditDto.setEntityType(joinPoint.getSignature().getDeclaringType().getSimpleName());
            auditDto.setOperationType(joinPoint.getSignature().getName());
            auditDto.setCreatedBy(authenticationService.getTokenFromSecurityContext());
            auditDto.setModifiedBy(authenticationService.getTokenFromSecurityContext());
            auditDto.setCreatedAt(OffsetDateTime.now());
            auditDto.setModifiedAt(OffsetDateTime.now());
            auditDto.setEntityJson(oldJson);
            auditDto.setNewEntityJson(newJson);

            auditService.audit(auditDto);
            log.info("Аудит успешен для profileId: {}", profileId);

        } catch (Exception e) {
            log.error("Ошибка при логировании аудита: {}", e.getMessage());
        }
    }
}

