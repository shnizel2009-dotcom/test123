package com.bank.transfer.kafka.consumer;

import com.bank.transfer.dto.AuditDto;
import com.bank.transfer.entities.Audit;
import com.bank.transfer.mappers.AuditMapper;
import com.bank.transfer.services.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuditConsumer {

    private final AuditService auditService;
    private final AuditMapper auditMapper;

    @KafkaListener(topics = "${kafka.topics.audit}", groupId = "${spring.kafka.group-id}")
    public void consumeAudit(AuditDto dto) {
        Audit audit = auditMapper.toEntity(dto);
        auditService.saveAudit(audit);
    }
}
