package com.bank.authorization.audit;

import com.bank.authorization.dto.AuditDto;
import com.bank.authorization.dto.UserDto;
import com.bank.authorization.entity.User;
import com.bank.authorization.repository.UserRepository;
import com.bank.authorization.services.AuditService;
import com.bank.authorization.util.SecurityContextService;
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

@RequiredArgsConstructor
@Slf4j
@Aspect
@Component

public class AuditAspect {

    private static final ThreadLocal<User> oldUserHolder = new ThreadLocal<>();

    private final AuditService auditService;
    private final UserRepository userRepository;
    private final SecurityContextService securityContextService;
    private final  ObjectMapper objectMapper;


    private AuditDto buildAuditDto(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        UserDto userDto = (UserDto) args[0];
        Long profileId = userDto.getProfileId();
        String entityType = args[0].getClass().getSimpleName();
        String operationType = joinPoint.getSignature().getName();
        OffsetDateTime createdAt = OffsetDateTime.now();
        OffsetDateTime modifiedAt = OffsetDateTime.now();

        AuditDto auditDto = new AuditDto();
        auditDto.setEntityType(entityType);
        auditDto.setOperationType(operationType);
        auditDto.setCreatedBy(securityContextService.getTokenFromSecurityContext());
        auditDto.setModifiedBy(securityContextService.getTokenFromSecurityContext());
        auditDto.setCreatedAt(createdAt);
        auditDto.setModifiedAt(modifiedAt);
        return auditDto;
    }

    @AfterReturning("execution(* com.bank.authorization.services.UserServiceImpl.createUser(..))")
    public void logCreateAudit(JoinPoint joinPoint) {
        AuditDto auditDto = buildAuditDto(joinPoint);
        auditDto.setNewEntityJson("");
        auditDto.setEntityJson("");
        log.info(">>> Аудит: метод createUser успешно выполнен");
        try {
            auditService.audit(auditDto);
        } catch (Exception e) {
            log.error(">>> Ошибка в auditService.audit: " + e.getMessage());
        }
    }

    @Before("execution(* com.bank.authorization.services.UserServiceImpl.updateUser(..))")
    public void saveOldUser(JoinPoint joinPoint) {
        UserDto userDto = (UserDto) joinPoint.getArgs()[0];
        Long profileId = userDto.getProfileId();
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
            UserDto userDto = (UserDto) joinPoint.getArgs()[0];
            Long profileId = userDto.getProfileId();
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

            AuditDto auditDto = buildAuditDto(joinPoint);
            auditDto.setEntityJson(oldJson);
            auditDto.setNewEntityJson(newJson);

            auditService.audit(auditDto);
            log.info("Аудит успешен для profileId: {}", profileId);

        } catch (Exception e) {
            log.error("Ошибка  логирования аудита: {}", e.getMessage());
        }
    }
}

