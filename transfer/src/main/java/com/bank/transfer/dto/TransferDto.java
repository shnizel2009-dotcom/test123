package com.bank.transfer.dto;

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

    BigDecimal amount;

    String purpose;

    Long accountDetailsId;

    public abstract String getEntityType();
}
