package com.bank.transfer.kafka.consumer;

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

    @KafkaListener(topics = "${kafka.topics.request-transfer}", groupId = "${spring.kafka.group-id}")
    public void checkUpTransfer(TransferDto dto) {
        transferService.requestAntiFraud(dto);
    }

    @KafkaListener(topics = "${kafka.topics.suspicious-update}", groupId = "${spring.kafka.group-id}")
    public void confirmTransfer(AntiFraudTransferDto dto) {
        transferService.processTransfer(dto);
    }
}
