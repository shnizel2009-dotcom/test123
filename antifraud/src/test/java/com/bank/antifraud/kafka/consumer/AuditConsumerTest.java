package com.bank.antifraud.kafka.consumer;

import com.bank.antifraud.dto.AuditDto;
import com.bank.antifraud.enums.OperationType;
import com.bank.antifraud.enums.TransferType;
import com.bank.antifraud.services.AuditService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class AuditConsumerTest {

    @Mock
    private AuditService auditService;

    @InjectMocks
    private AuditConsumerImpl auditConsumer;

    @Test
    public void testHandleAuditEvent() {
        final AuditDto auditDto = new AuditDto();
        auditDto.setEntityType(TransferType.CARD);
        auditDto.setOperationType(OperationType.APPROVE.name());
        auditConsumer.handleAuditEvent(auditDto);
        Mockito.verify(auditService).logAudit(auditDto);
    }
}
