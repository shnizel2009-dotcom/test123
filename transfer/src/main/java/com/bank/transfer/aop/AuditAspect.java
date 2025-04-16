package com.bank.transfer.aop;

import com.bank.transfer.services.AuditService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Aspect
@Component
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AuditAspect {
    private final AuditService auditService;
    private final ObjectMapper objectMapper;

    @Pointcut("execution(* com.bank.transfer.services.TransferService.requestAntiFraud(..))")
    public void savePointcut() {

    }

    @Pointcut("execution(* com.bank.transfer.services.TransferService.processTransfer(..))")
    public void updatePointcut() {
    }

    @Around("savePointcut()")
    public Object auditSave(ProceedingJoinPoint joinPoint) throws Throwable {
        Object entity = joinPoint.getArgs()[0];
        if (entity == null) {
            log.error("Entity is null");
            throw new IllegalArgumentException("Entity must not be null");
        }
        String entityJson = objectMapper.writeValueAsString(entity);
        String newEntityJson = objectMapper.writeValueAsString(joinPoint.proceed());
        auditService.createAudit(entityJson, newEntityJson, entity);
        return newEntityJson;
    }

    @Around("updatePointcut()")
    public Object auditUpdate(ProceedingJoinPoint joinPoint) throws Throwable {
        Object entity = joinPoint.getArgs()[0];
        if (entity == null) {
            log.error("Entity is null.");
            throw new IllegalArgumentException("Entity must not be null");
        }
        String entityJson = objectMapper.writeValueAsString(entity);
        String newEntityJson = objectMapper.writeValueAsString(joinPoint.proceed());
        auditService.updateAudit(entityJson, newEntityJson, entity);
        return newEntityJson;
    }
}
