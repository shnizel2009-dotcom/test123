package com.bank.authorization.entity;

import lombok.Getter;

@Getter
public enum Role {
    ADMIN("Администратор"),
    USER("Пользователь");

    private final String discription;

    Role(String discription) {
        this.discription = discription;
    }
}
