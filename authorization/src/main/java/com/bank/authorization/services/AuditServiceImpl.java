package com.bank.authorization.services;

import com.bank.authorization.repository.AuditRepository;
import com.bank.authorization.dto.AuditDto;
import com.bank.authorization.entity.Audit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.annotations.TypeRegistration;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@RequiredArgsConstructor
@Service
public class AuditServiceImpl implements AuditService {

    private final AuditRepository auditRepository;

    @Transactional
    @Override
    public void audit(AuditDto auditDTO) {
        if (auditDTO == null) {
            log.error("Ошибка: получен пустой объект AuditDto");
            throw new IllegalArgumentException("AuditDto не может быть null");
        }

        Audit audit = new Audit();
        audit.setEntityType(auditDTO.getEntityType());
        audit.setOperationType(auditDTO.getOperationType());
        audit.setCreatedBy(auditDTO.getCreatedBy());
        audit.setModifiedBy(auditDTO.getModifiedBy());
        audit.setCreatedAt(auditDTO.getCreatedAt());
        audit.setModifiedAt(auditDTO.getModifiedAt());
        audit.setNewEntityJson(auditDTO.getNewEntityJson());
        audit.setEntityJson(auditDTO.getEntityJson());

        try {
            this.auditRepository.save(audit);
            log.info("Аудит для сущности типа {} успешно сохранен", auditDTO.getEntityType());
        } catch (Exception e) {
            log.error("Ошибка при сохранении аудита для сущности типа {}: {}", auditDTO.getEntityType(), e.getMessage(), e);
            throw new RuntimeException("Ошибка при сохранении аудита", e);
        }
    }
}

