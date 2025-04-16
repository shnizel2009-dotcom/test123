package com.bank.transfer.dto;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
public class AntiFraudTransferDto {

    Long transferId;

    BigDecimal amount;

    String entityType;

    Boolean isBlocked;

    Boolean isSuspicious;

    public Long getId() {
        return transferId;
    }
}
