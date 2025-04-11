package com.bank.authorization.exception;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.stereotype.Component;
import org.springframework.util.backoff.FixedBackOff;

import java.util.Arrays;

@Slf4j
@Component
@Aspect
public class GlobalExceptionHandler {
    @Bean
    public DefaultErrorHandler errorHandler() {

        FixedBackOff fixedBackOff = new FixedBackOff(1000L, 1L);

        return new DefaultErrorHandler((consumerRecord, exception) -> {
            log.error("в классе {} произошла ошибка: {}. Стек вызовов: {}. Топик: {}. Сообщение: {}",
                    exception
                            .getClass()
                            .getSimpleName()
                    , exception.getMessage()
                    , Arrays.toString(exception.getStackTrace())
                    , consumerRecord.topic(), consumerRecord.value());

        }, fixedBackOff);

    }
}
