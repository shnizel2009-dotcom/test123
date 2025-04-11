package com.bank.transfer.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public abstract class TransferDto {
    Long id;

    @NotNull
    BigDecimal amount;

    String purpose;

    @NotNull
    Long accountDetailsId;

    public abstract String getEntityType();
}
