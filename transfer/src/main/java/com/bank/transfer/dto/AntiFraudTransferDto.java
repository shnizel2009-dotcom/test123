package com.bank.transfer.dto;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Data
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
