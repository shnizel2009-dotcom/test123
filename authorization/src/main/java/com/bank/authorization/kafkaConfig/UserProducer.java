package com.bank.authorization.kafkaConfig;

import com.bank.authorization.dto.UserDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserProducer {

    private final KafkaSenderService kafkaSenderService;


    public void createUser(UserDto userDto, String jwtToken) {
        kafkaSenderService.sendWithToken(userDto, "user.create", jwtToken);
    }

    public void updateUser(UserDto userDto, String jwtToken) {
        kafkaSenderService.sendWithToken(userDto, "user.update", jwtToken);
    }

    public void deleteUser(UserDto userDto, String jwtToken) {
        kafkaSenderService.sendWithToken(userDto, "user.delete", jwtToken);
    }

    public void getUser(UserDto userDto, String jwtToken) {
        kafkaSenderService.sendWithToken(userDto, "user.get", jwtToken);
    }
}
