package com.bank.authorization.kafkaConfig;

import com.bank.authorization.dto.UserDto;
import com.bank.authorization.services.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Slf4j
@Service
public class UserConsumer {

    private final UserService userService;
    private final KafkaEventHandler kafkaEventHandler;


    @KafkaListener(topics = "user.create", groupId = "user-group")
    public void listenCreate(ConsumerRecord<String, UserDto> record) {
        log.debug("Получено сообщение о создании пользователя " +
                ", выполняем проверку токена и прав доступа.");

        if (!kafkaEventHandler.isAuthorizedKafka(record.headers())) {
            return;
        }

        UserDto userDto = record.value();
        try {
            userService.createUser(userDto);
            log.info("Пользователь успешно создан: {}", userDto.getRoles());
        } catch (Exception e) {
            kafkaEventHandler.kafkaError(e);
        }
    }

    @KafkaListener(topics = "user.update", groupId = "user-group")
    public void listenUpdate(ConsumerRecord<String, UserDto> record) {
        log.debug("Получено сообщение об обновлении пользователя ." +
                "Выполняем проверку токена  и прав доступа ");

        if (!kafkaEventHandler.isAuthorizedKafka(record.headers())) {
            return;
        }

        UserDto userDto = record.value();
        if (userDto == null || userDto.getProfileId() == null) {
            log.warn("Некорректные данные в сообщении: userDto или profileId == null. Топик={}, значение={}",
                    record.topic(), record.value());
            return;
        }

        try {
            userService.updateUser(userDto,userDto.getProfileId());
            log.info("Пользователь успешно обновлен ");
        } catch (Exception e) {
            kafkaEventHandler.kafkaError(e);
        }
    }

    @KafkaListener(topics = "user.delete", groupId = "user-group")
    public void listenDelete(ConsumerRecord<String, UserDto> record) {
        log.debug("Получено сообщение об удалении пользователя ." +
                "Выполняем проверку токена и прав доступа ");

        if (!kafkaEventHandler.isAuthorizedKafka(record.headers())) {
            return;
        }

        UserDto userDto = record.value();
        try {
            userService.deleteUser(userDto.getProfileId());
            log.info("Удален пользователь с номером " + userDto.getProfileId());
        } catch (Exception e) {
            kafkaEventHandler.kafkaError(e);
        }
    }

    @KafkaListener(topics = "user.get", groupId = "user-group")
    public void listenGet(ConsumerRecord<String, UserDto> record) {
        log.debug("Получено сообщение о запросе данных  пользователя ." +
                "Выполняем проверку токена");

        if (!kafkaEventHandler.isAuthorizedKafka(record.headers())) {
            return;
        }

        UserDto userDto = record.value();
        try {
            userService.findByProfileId(userDto.getProfileId());
            log.info("Получен пользователь с ProfileId :" + userDto.getProfileId() + " и с ролью: " + " "
                    + userDto.getRoles());
        } catch (Exception e) {
            kafkaEventHandler.kafkaError(e);
        }
    }
}