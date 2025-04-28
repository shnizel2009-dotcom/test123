package com.bank.antifraud.kafka.consumer;

import com.bank.antifraud.dto.AbstractSuspiciousTransferDto;
import com.bank.antifraud.services.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AuditConsumerImpl implements AuditConsumer {

    private final AuditService auditService;

    @Override
    @KafkaListener(
            topics = "audit-events-for-antifraud",
            groupId = "antifraud-audit-group",
            containerFactory = "auditKafkaListenerContainerFactory"
    )
    public void handleAuditEvent(AbstractSuspiciousTransferDto transferDto) {
        log.info("Received audit event: {}", transferDto);
        auditService.logAudit(transferDto);
    }
}
