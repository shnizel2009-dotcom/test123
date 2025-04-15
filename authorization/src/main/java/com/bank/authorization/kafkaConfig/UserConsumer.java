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

    private static final String NO_RIGHTS = "Недостаточно прав для выполнения операции.";
    private static final String TOKEN_VALIDATION_FAILED = "JWT токен невалиден, запрос отклонен.";
    public static final String KAFKA_PROCESSING_ERROR = "Ошибка при обработке сообщения в Kafka: {}";


    @KafkaListener(topics = "user.create", groupId = "user-group")
    public void listenCreate(ConsumerRecord<String, UserDto> record) {
        log.info("Получено сообщение о создании пользователя " +
                ", выполняем проверку токена и прав доступа.");  //

        if (!jwtTokenFilter.validateAndExtractToken(record.headers())) {
            log.error(TOKEN_VALIDATION_FAILED);
            return;
        } else if (!jwtTokenFilter.roleAuth(record.headers())) {
            log.error(NO_RIGHTS);
            return;
        }

        UserDto userDto = record.value();
        try {
            userService.createUser(userDto);
            log.info("Пользователь успешно создан: {}", userDto.getRoles());
        } catch (Exception e) {
            log.error(KAFKA_PROCESSING_ERROR, e.getMessage(), e);
            throw new RuntimeException();
        }
    }

    @KafkaListener(topics = "user.update", groupId = "user-group")
    public void listenUpdate(ConsumerRecord<String, UserDto> record) {
        log.info("Получено сообщение об обновлении пользователя ." +
                "Выполняем проверку токена  и прав доступа ");

        if (!jwtTokenFilter.validateAndExtractToken(record.headers())) {
            log.error(TOKEN_VALIDATION_FAILED);
            return;
        }
        if (!jwtTokenFilter.roleAuth(record.headers())) {
            log.error(NO_RIGHTS);
            return;
        }
        UserDto userDto = record.value();
        try {
            userService.updateUser(userDto.getProfileId(), userDto);
            log.info("Пользователь успешно обновлен ");
        } catch (Exception e) {
            log.error(KAFKA_PROCESSING_ERROR, e.getMessage(), e);
            throw new RuntimeException();
        }
    }

    @KafkaListener(topics = "user.delete", groupId = "user-group")
    public void listenDelete(ConsumerRecord<String, UserDto> record) {
        log.info("Получено сообщение об удалении пользователя ." +
                "Выполняем проверку токена и прав доступа ");

        if (!jwtTokenFilter.validateAndExtractToken(record.headers())) {
            log.error(TOKEN_VALIDATION_FAILED);
            return;
        }
        if (!jwtTokenFilter.roleAuth(record.headers())) {
            log.error(NO_RIGHTS);
            return;
        }

        UserDto userDto = record.value();
        try {
            userService.deleteUser(userDto.getProfileId());
            log.info("Удален пользователь с номером " + userDto.getProfileId());
        } catch (Exception e) {
            log.error(KAFKA_PROCESSING_ERROR, e.getMessage(), e);
            throw new RuntimeException();
        }
    }

    @KafkaListener(topics = "user.get", groupId = "user-group")
    public void listenGet(ConsumerRecord<String, UserDto> record) {
        log.info("Получено сообщение о запросе данных  пользователя ." +
                "Выполняем проверку токена");

        if (!jwtTokenFilter.validateAndExtractToken(record.headers())) {
            log.error(TOKEN_VALIDATION_FAILED);
            return;
        }
        UserDto userDto = record.value();
        try {
            userService.findByProfileId(userDto.getProfileId());
            log.info("Получен пользователь с ProfileId :" + userDto.getProfileId() + " и с ролью: " + " "
                    + userDto.getRoles());
        } catch (Exception e) {
            log.error(KAFKA_PROCESSING_ERROR, e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }
}