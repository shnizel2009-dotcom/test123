package com.bank.transfer.dto;

import com.bank.transfer.enums.EntityType;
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

    EntityType entityType;

    Boolean isBlocked;

    Boolean isSuspicious;

    public Long getId() {
        return transferId;
    }
}
