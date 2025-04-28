package com.bank.transfer.kafka.producer;

import com.bank.transfer.dto.AntiFraudTransferDto;
import com.bank.transfer.dto.TransferDto;
import com.bank.transfer.properties.TopicsProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TransferProducer {

    private final TopicsProperties topicsProperties;

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void sendAccountTransfer(TransferDto dto) {

        kafkaTemplate.send(topicsProperties.getTransferAccount(), dto);
    }

    public void sendCardTransfer(TransferDto dto) {
        kafkaTemplate.send(topicsProperties.getTransferCard(), dto);
    }

    public void sendPhoneTransfer(TransferDto dto) {
        kafkaTemplate.send(topicsProperties.getTransferPhone(), dto);
    }

    public void getAntiFraudCheckUp(AntiFraudTransferDto dto) {
        kafkaTemplate.send(topicsProperties.getSuspiciousCreate(), dto);
    }
}
