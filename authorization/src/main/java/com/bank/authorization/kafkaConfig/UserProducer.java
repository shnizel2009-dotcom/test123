package com.bank.authorization.kafkaConfig;

import com.bank.authorization.dto.UserDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@EnableKafka
public class UserProducer {

    private final KafkaTemplate<String, UserDto> kafkaTemplate;


    @Autowired
    public UserProducer(KafkaTemplate<String
            , UserDto> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;

    }

    public void sendWithToken(UserDto userDto, String topic, String jwtToken) {
        log.info("Отправляем токен в Kafka: {}", jwtToken);
        kafkaTemplate.send(MessageBuilder
                .withPayload(userDto)
                .setHeader(KafkaHeaders.TOPIC, topic)
                .setHeader("Authorization", "Bearer " + jwtToken)
                .build()
        );
    }

    public void createUser(UserDto userDto, String jwtToken) {
        sendWithToken(userDto, "user.create", jwtToken);
    }

    public void updateUser(UserDto userDto, String jwtToken) {
        sendWithToken(userDto, "user.update", jwtToken);
    }

    public void deleteUser(UserDto userDto, String jwtToken) {
        sendWithToken(userDto, "user.delete", jwtToken);
    }

    public void getUser(UserDto userDto, String jwtToken) {
        sendWithToken(userDto, "user.get", jwtToken);
    }
}
