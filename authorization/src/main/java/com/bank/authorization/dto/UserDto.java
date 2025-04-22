package com.bank.authorization.dto;

import com.bank.authorization.entity.Role;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@NotNull
public class  UserDto {

    @NotNull(message = "Поле roles не может быть пустым")
    Role roles;
    @NotNull(message = "Поле profile_id не может быть пустым")
    @Size(max = 500, message = "profileId  должен быть < 500")
    Long profileId;
    @NotNull(message = "Поле password не может быть пустым")
    String password;
}
