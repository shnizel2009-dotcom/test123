package com.bank.transfer.services;

import com.bank.transfer.entities.Audit;
import com.bank.transfer.enums.OperationType;
import com.bank.transfer.exceptions.GetIdException;
import com.bank.transfer.repositories.AuditRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.InvocationTargetException;
import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AuditServiceImpl implements AuditService {

    private final AuditRepository auditRepository;
    private final ObjectMapper objectMapper;

    private Audit buildAudit(Object entity, String entityJson, String newEntityJson, OperationType operation, Audit previousAudit) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String user = auth != null ? auth.getName() : "SYSTEM";

        return Audit.builder()
                .entityType(entity.getClass().getSimpleName())
                .operationType(operation)
                .createdBy(previousAudit != null ? previousAudit.getCreatedBy() : user)
                .createdAt(previousAudit != null ? previousAudit.getCreatedAt() : Instant.now())
                .modifiedBy(operation == OperationType.UPDATE ? user : null)
                .modifiedAt(operation == OperationType.UPDATE ? Instant.now() : null)
                .entityJson(entityJson)
                .newEntityJson(newEntityJson)
                .build();
    }

    private Long extractId(Object entity) {
        try {
            return (Long) entity.getClass().getMethod("getId").invoke(entity);
        } catch (EntityNotFoundException | NoSuchMethodException | IllegalAccessException |
                 InvocationTargetException e) {
            log.error("ID сущности {} не найдено", entity);
            throw new GetIdException("Entity ID not found", e);
        }
    }

    @Override
    public void createAudit(Object entity, Object newEntity) {
        String entityJson;
        String newEntityJson;
        try {
            entityJson = objectMapper.writeValueAsString(entity);
            newEntityJson = objectMapper.writeValueAsString(newEntity);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        try {
            Audit audit = buildAudit(entity, entityJson, newEntityJson, OperationType.CREATE, null);
            auditRepository.save(audit);
        } catch (DataIntegrityViolationException e) {
            log.error("Error saving audit", e);
            throw new DataIntegrityViolationException("Error saving audit", e);
        }
    }

    @Override
    public void updateAudit(Object entity, Object newEntity) {
        String entityJson;
        String newEntityJson;
        try {
            entityJson = objectMapper.writeValueAsString(entity);
            newEntityJson = objectMapper.writeValueAsString(newEntity);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        try {
            Long entityId = extractId(entity);
            Optional<Audit> previousAudit = auditRepository.findById(entityId);

            Audit audit = buildAudit(entity, entityJson, newEntityJson, OperationType.UPDATE, previousAudit.orElse(null));
            auditRepository.save(audit);
        } catch (DataIntegrityViolationException e) {
            log.error("Error updating audit", e);
            throw new DataIntegrityViolationException("Error updating audit", e);
        }
    }

    @Override
    public void saveAudit(Audit audit) {
        auditRepository.save(audit);
    }
}
