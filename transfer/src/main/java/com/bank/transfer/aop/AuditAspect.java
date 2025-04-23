package com.bank.transfer.aop;

import com.bank.transfer.services.AuditService;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class AuditAspect {
    private final AuditService auditService;

    private Object handleAudit(ProceedingJoinPoint joinPoint, boolean isCreate) throws Throwable {
        final Object oldEntity = joinPoint.getArgs()[0];
        if (oldEntity == null) {
            log.error("Cannot audit {}: entity is null ", joinPoint.getSignature().getName());
            throw new IllegalArgumentException("Entity must not be null");
        }
        Object result = null;
        try {
            result = joinPoint.proceed();
        } catch (JsonProcessingException e) {
            log.error("Audit failed in {}: JSON serialization error", joinPoint.getSignature().getName(), e);
        }

        if (result == null) {
            log.info("Result of proceed() is null {}", joinPoint.getSignature().getName());
        }

        if (isCreate) {
            auditService.createAudit(oldEntity, result);
        } else {
            auditService.updateAudit(oldEntity, result);
        }
        return result;
    }

    @Pointcut("execution(* com.bank.transfer.services.TransferService.requestAntiFraud(..))")
    public void savePointcut() {

    }

    @Pointcut("execution(* com.bank.transfer.services.TransferService.processTransfer(..))")
    public void updatePointcut() {
    }

    @Around("savePointcut()")
    public Object auditSave(ProceedingJoinPoint joinPoint) throws Throwable {
        return handleAudit(joinPoint, true);
    }

    @Around("updatePointcut()")
    public Object auditUpdate(ProceedingJoinPoint joinPoint) throws Throwable {
        return handleAudit(joinPoint, false);
    }
}
