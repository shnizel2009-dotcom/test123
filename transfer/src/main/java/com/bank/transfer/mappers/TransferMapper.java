package com.bank.transfer.mappers;

import com.bank.transfer.dto.AccountTransferDto;
import com.bank.transfer.dto.CardTransferDto;
import com.bank.transfer.dto.PhoneTransferDto;
import com.bank.transfer.entities.AccountTransfer;
import com.bank.transfer.entities.CardTransfer;
import com.bank.transfer.entities.PhoneTransfer;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TransferMapper {
    PhoneTransfer toEntity(PhoneTransferDto dto);

    PhoneTransferDto toDto(PhoneTransfer entity);

    AccountTransfer toEntity(AccountTransferDto dto);

    AccountTransferDto toDto(AccountTransfer entity);

    CardTransfer toEntity(CardTransferDto dto);

    CardTransferDto toDto(CardTransfer entity);
}
