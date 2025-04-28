package com.bank.antifraud.kafka.consumer;

import com.bank.antifraud.dto.AbstractSuspiciousTransferDto;

public interface AuditConsumer {

    void handleAuditEvent(AbstractSuspiciousTransferDto dto);
}
