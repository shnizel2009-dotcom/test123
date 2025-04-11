package com.bank.transfer.kafka;

import com.bank.transfer.dto.AntiFraudTransferDto;
import com.bank.transfer.dto.TransferDto;
import com.bank.transfer.services.TransferService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TransferConsumer {
    private final TransferService transferService;

    @KafkaListener(topics = "request.transfer", groupId = "my_group")
    public void checkUpTransfer(TransferDto dto) {
        transferService.requestAntiFraud(dto);
    }

    @KafkaListener(topics = "suspicious-transfers.update", groupId = "my_group")
    public void confirmTransfer(AntiFraudTransferDto dto) {
        transferService.processTransfer(dto);
    }
}
