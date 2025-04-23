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

    private final KafkaTemplate<String, TransferDto> kafkaTemplateTransfer;
    private final KafkaTemplate<String, AntiFraudTransferDto> kafkaTemplateAntiFraud;

    public void sendAccountTransfer(TransferDto dto) {

        kafkaTemplateTransfer.send(topicsProperties.getTransferAccount(), dto);
    }

    public void sendCardTransfer(TransferDto dto) {
        kafkaTemplateTransfer.send(topicsProperties.getTransferCard(), dto);
    }

    public void sendPhoneTransfer(TransferDto dto) {
        kafkaTemplateTransfer.send(topicsProperties.getTransferPhone(), dto);
    }

    public void getAntiFraudCheckUp(AntiFraudTransferDto dto) {
        kafkaTemplateAntiFraud.send(topicsProperties.getSuspiciousCreate(), dto);
    }
}
