package com.bank.transfer.kafka;

import com.bank.transfer.dto.AntiFraudTransferDto;
import com.bank.transfer.dto.TransferDto;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TransferProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void sendAccountTransfer(TransferDto dto) {

        kafkaTemplate.send("transfer.account", dto);
    }

    public void sendCardTransfer(TransferDto dto) {
        kafkaTemplate.send("transfer.card", dto);
    }

    public void sendPhoneTransfer(TransferDto dto) {
        kafkaTemplate.send("transfer.phone", dto);
    }

    public void getAntiFraudCheckUp(AntiFraudTransferDto dto) {
        kafkaTemplate.send("suspicious-transfers.create", dto);
    }
}
