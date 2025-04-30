package com.bank.antifraud.kafka.producer;

import com.bank.antifraud.dto.TransferAntiFraudDto;
import com.bank.antifraud.enums.OperationType;
import com.bank.antifraud.enums.TransferType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import java.math.BigDecimal;

@ExtendWith(MockitoExtension.class)
public class SuspiciousTransferProducerTest {

    @Mock
    private KafkaTemplate<String, TransferAntiFraudDto> kafkaTemplate;
    @InjectMocks
    private SuspiciousTransferProducerImpl producer;

    @Test
    public void testSendApprovedEvent() {
        final TransferAntiFraudDto dto = createDto(OperationType.APPROVE);
        producer.sendApprovedEvent(dto);
        Mockito.verify(kafkaTemplate).send("suspicious-transfers.approved", dto);
    }

    @Test
    public void testSendBlockedEvent() {
        final TransferAntiFraudDto dto = createDto(OperationType.BLOCK);
        producer.sendBlockedEvent(dto);
        Mockito.verify(kafkaTemplate).send("suspicious-transfers.blocked", dto);
    }

    private TransferAntiFraudDto createDto(OperationType operationType) {
        TransferAntiFraudDto dto = new TransferAntiFraudDto();
        dto.setTransferId(1L);
        dto.setAmount(BigDecimal.valueOf(100));
        dto.setEntityType(TransferType.CARD);
        if (operationType == OperationType.APPROVE) {
            dto.setIsBlocked(false);
            dto.setIsSuspicious(false);
        } else {
            dto.setIsBlocked(true);
            dto.setIsSuspicious(true);
        }
        return dto;
    }
}
