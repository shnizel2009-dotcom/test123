package com.bank.authorization.audit;

import com.bank.authorization.dto.AuditDto;
import com.bank.authorization.dto.UserDto;
import com.bank.authorization.entity.User;
import com.bank.authorization.repository.UserRepository;
import com.bank.authorization.services.AuditService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;

@Slf4j
@Aspect
@Component

public class AuditAspect {

    private final AuditService auditService;
    private final UserRepository userRepository;


    @Autowired
    public AuditAspect(AuditService auditService
            , UserRepository userRepository) {
        this.auditService = auditService;
        this.userRepository = userRepository;

    }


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
        auditDto.setCreatedBy(getTokenFromSecurityContext());
        auditDto.setModifiedBy(getTokenFromSecurityContext());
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

    @AfterReturning("execution(* com.bank.authorization.services.UserServiceImpl.updateUser(..))")
    public void logUpdateAudit(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        Long profileId = (Long) args[0];
        UserDto userDto = (UserDto) args[1];
        String entityType = joinPoint.getSignature().getDeclaringType().getSimpleName();
        String operationType = joinPoint.getSignature().getName();
        OffsetDateTime createdAt = OffsetDateTime.now();
        OffsetDateTime modifiedAt = OffsetDateTime.now();
        String newEntityJson = "";
        String entityJson = "";

        AuditDto auditDto = new AuditDto();
        auditDto.setEntityType(entityType);
        auditDto.setOperationType(operationType);
        auditDto.setCreatedBy(getTokenFromSecurityContext());
        auditDto.setModifiedBy(getTokenFromSecurityContext());
        auditDto.setCreatedAt(createdAt);
        auditDto.setModifiedAt(modifiedAt);
        auditDto.setNewEntityJson(newEntityJson);
        auditDto.setEntityJson(entityJson);
        log.info(">>> Аудит: метод updateUser успешно выполнен для profileId: " + profileId);
        try {
            User oldUser = userRepository.findByProfileId(profileId)
                    .orElseThrow(() -> new IllegalArgumentException
                            ("Пользователь с profileId " + profileId + " не найден"));
            User newUser = userRepository.findByProfileId(profileId)
                    .orElseThrow(() -> new IllegalArgumentException
                            ("Пользователь с profileId " + profileId + " не найден"));
            ObjectMapper objectMapper = new ObjectMapper();
            entityJson = objectMapper.writeValueAsString(oldUser);
            newEntityJson = objectMapper.writeValueAsString(newUser);
            auditDto.setNewEntityJson(newEntityJson);
            auditDto.setEntityJson(entityJson);
            auditService.audit(auditDto);
        } catch (Exception e) {
            log.error(">>> Ошибка в auditService.audit: " + e.getMessage());
        }
    }

    public String getTokenFromSecurityContext() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication.getPrincipal() != null) {
            log.info("Данные для заполнения аудита извлечены");
            return (String) authentication.getPrincipal();
        }
        log.error("Пользователь не аутентифицирован ");
        return null;
    }

}


