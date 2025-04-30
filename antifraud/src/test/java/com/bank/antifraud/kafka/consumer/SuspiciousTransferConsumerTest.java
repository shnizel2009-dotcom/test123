package com.bank.antifraud.kafka.consumer;

import com.bank.antifraud.dto.TransferAntiFraudDto;
import com.bank.antifraud.enums.TransferType;
import com.bank.antifraud.services.SuspiciousTransferService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;

@ExtendWith(MockitoExtension.class)
public class SuspiciousTransferConsumerTest {

    @Mock
    private SuspiciousTransferService service;
    @InjectMocks
    private SuspiciousTransferConsumerImpl consumer;

    @Test
    public void testHandleTransfer() {
        TransferAntiFraudDto dto = new TransferAntiFraudDto(
                1L,
                BigDecimal.valueOf(100),
                TransferType.CARD,
                false,
                false);
        consumer.handleTransfer(dto);
        Mockito.verify(service).createSuspiciousTransfer(dto);
    }
}
