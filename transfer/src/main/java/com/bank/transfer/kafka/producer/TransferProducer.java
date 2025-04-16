package com.bank.transfer.kafka.producer;

import com.bank.transfer.dto.AntiFraudTransferDto;
import com.bank.transfer.dto.TransferDto;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TransferProducer {
    @Value("${kafka.topics.transfer-account}")
    private String accountTopic;

    @Value("${kafka.topics.transfer-card}")
    private String cardTopic;

    @Value("${kafka.topics.transfer-phone}")
    private String phoneTopic;

    @Value("${kafka.topics.suspicious-create}")
    private String fraudCheckTopic;

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void sendAccountTransfer(TransferDto dto) {

        kafkaTemplate.send(accountTopic, dto);
    }

    public void sendCardTransfer(TransferDto dto) {
        kafkaTemplate.send(cardTopic, dto);
    }

    public void sendPhoneTransfer(TransferDto dto) {
        kafkaTemplate.send(phoneTopic, dto);
    }

    public void getAntiFraudCheckUp(AntiFraudTransferDto dto) {
        kafkaTemplate.send(fraudCheckTopic, dto);
    }
}
