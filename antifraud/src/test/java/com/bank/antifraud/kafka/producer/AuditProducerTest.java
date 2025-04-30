package com.bank.antifraud.kafka.producer;

import com.bank.antifraud.dto.AuditDto;
import com.bank.antifraud.enums.OperationType;
import com.bank.antifraud.enums.TransferType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import java.sql.Timestamp;
import java.time.LocalDateTime;

@ExtendWith(MockitoExtension.class)
public class AuditProducerTest {

    @Mock
    private KafkaTemplate<String, AuditDto> kafkaTemplate;
    @InjectMocks
    private AuditProducerImpl auditProducer;

    @Test
    public void testSendAuditEvent() {
        AuditDto dto = new AuditDto(
                1L,
                TransferType.CARD,
                OperationType.APPROVE.name(),
                1L,
                "antifraud",
                "modifiedBy",
                Timestamp.valueOf("2002-10-10 12:00:00"),
                Timestamp.valueOf(LocalDateTime.now()),
                "NewJson",
                "OldJson"
        );
        auditProducer.sendAuditEvent(dto);
        Mockito.verify(kafkaTemplate).send("audit-events", dto);
    }
}
