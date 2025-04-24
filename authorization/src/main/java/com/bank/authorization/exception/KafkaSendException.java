package com.bank.authorization.exception;

public class KafkaSendException extends RuntimeException {

    private static final String DEFAULT_MESSAGE = "Ошибка при отправке в Kafka";

    public KafkaSendException(Throwable cause) {
        super(DEFAULT_MESSAGE, cause);
    }
}
