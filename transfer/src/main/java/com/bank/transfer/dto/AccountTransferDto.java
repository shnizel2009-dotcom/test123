package com.bank.transfer.dto;

import com.bank.transfer.enums.EntityType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@ToString
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
public class AccountTransferDto extends TransferDto {

    Long accountNumber;

    @Override
    public EntityType getEntityType() {
        return EntityType.ACCOUNT;
    }
}
