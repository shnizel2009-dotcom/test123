package com.bank.authorization.dto;

import com.bank.authorization.entity.Role;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@NotNull
public class  UserDto {
    @NotNull
    Role roles;
    @NotNull
    Long profileId;
    @NotNull
    String password;
}
