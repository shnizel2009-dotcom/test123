package com.bank.account;

import com.bank.account.dto.AuditDto;
import com.bank.account.kafka.AuditProducer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AuditProducerTest {

    final AuditDto auditDto = AuditDto.builder()
            .entityType("Account")
            .operationType("CREATE")
            .build();

    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;

    @InjectMocks
    private AuditProducer auditProducer;

    @Test
    void sendAuditEvent() {
        auditProducer.sendAuditEvent(auditDto);
        verify(kafkaTemplate).send(eq("audit.log"), eq(auditDto));
    }
}
