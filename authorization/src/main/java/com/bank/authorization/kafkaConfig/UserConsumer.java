package com.bank.authorization.kafkaConfig;

import com.bank.authorization.dto.UserDto;
import com.bank.authorization.services.UserService;
import com.bank.authorization.util.JwtTokenFilter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Slf4j
@Service
public class UserConsumer {

    private final JwtTokenFilter jwtTokenFilter;
    private final UserService userService;

    @KafkaListener(topics = "user.create", groupId = "user-group")
    public void listenCreate(ConsumerRecord<String, UserDto> record) {
        log.info("Получено сообщение: {}", record.value());  //

        if (!jwtTokenFilter.validateAndExtractToken(record.headers())) {
            log.error("JWT токен невалиден, запрос отклонен.");
            return;
        }

        UserDto userDto = record.value();
        try {
            userService.createUser(userDto);
            log.info("Пользователь успешно создан: {}", userDto.getRoles());
        } catch (Exception e) {
            log.error("Ошибка при обработке сообщения в Kafka: {}", e.getMessage(), e);
            throw new RuntimeException("Ошибка при обработке сообщения в Kafka", e);
        }
    }

    @KafkaListener(topics = "user.update", groupId = "user-group")
    public void listenUpdate(ConsumerRecord<String, UserDto> record) {
        log.info("Получено сообщение об обновлении пользователя ." +
                "Выполняем проверку токена");

        if (!jwtTokenFilter.validateAndExtractToken(record.headers())) {
            log.error("JWT токен невалиден, запрос отклонен.");
            return;
        }
        UserDto userDto = record.value();
        try {
            userService.updateUser(userDto.getProfileId(), userDto);
            log.info("Пользователь успешно обновлен ");
        } catch (Exception e) {
            log.error("Ошибка при обработке сообщения в Kafka: {}", e.getMessage(), e);
            throw new RuntimeException("Ошибка при обработке сообщения в Kafka", e);
        }
    }

    @KafkaListener(topics = "user.delete", groupId = "user-group")
    public void listenDelete(ConsumerRecord<String, UserDto> record) {
        log.info("Получено сообщение об удалении пользователя ." + record.value() +
                "Выполняем проверку токена");

        if (!jwtTokenFilter.validateAndExtractToken(record.headers())) {
            log.error("JWT токен невалиден, запрос отклонен.");
            return;
        }

        UserDto userDto = record.value();
        try {
            userService.deleteUser(userDto.getProfileId());
            log.info("Удален пользователь с номером " + userDto.getProfileId());
        } catch (Exception e) {
            log.error("Ошибка при обработке сообщения в Kafka: {}", e.getMessage(), e);
            throw new RuntimeException("Ошибка при обработке сообщения в Kafka", e);
        }
    }

    @KafkaListener(topics = "user.get", groupId = "user-group")
    public void listenGet(ConsumerRecord<String, UserDto> record) {
        log.info("Получено сообщение о запросе данных  пользователя ." +
                "Выполняем проверку токена");

        if (!jwtTokenFilter.validateAndExtractToken(record.headers())) {
            log.error("JWT токен невалиден, запрос отклонен.");
            return;
        }
        UserDto userDto = record.value();
        try {
            userService.findByProfileId(userDto.getProfileId());
            log.info("Получен пользователь с ProfileId :" + userDto.getProfileId() + " и с ролью: " + " "
                    + userDto.getRoles());
        } catch (Exception e) {
            log.error("Ошибка при обработке сообщения в Kafka: {}", e.getMessage(), e);
            throw new RuntimeException("Ошибка при обработке сообщения в Kafka", e);
        }
    }
}