package com.bank.account;

import com.bank.account.dto.AuditDto;
import com.bank.account.kafka.AuditConsumer;
import com.bank.account.services.AuditService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AuditConsumerTest {

    final AuditDto auditDto = AuditDto.builder()
            .entityType("Account")
            .operationType("CREATE")
            .build();

    @Mock
    private AuditService auditService;

    @InjectMocks
    private AuditConsumer auditConsumer;

    @Test
    void consumeAuditEvent() {
        auditConsumer.consumeAuditEvent(auditDto);
        verify(auditService).saveAudit(auditDto);
    }

    @Test
    void exceptionHandling() {
        doThrow(new RuntimeException("Test exception")).when(auditService).saveAudit(auditDto);
        assertThrows(RuntimeException.class, () -> auditConsumer.consumeAuditEvent(auditDto));
        verify(auditService).saveAudit(auditDto);
    }
}
