package com.bank.transfer.mappers;

import com.bank.transfer.dto.AccountTransferDto;
import com.bank.transfer.dto.CardTransferDto;
import com.bank.transfer.dto.PhoneTransferDto;
import com.bank.transfer.dto.TransferDto;
import com.bank.transfer.entities.AccountTransfer;
import com.bank.transfer.entities.CardTransfer;
import com.bank.transfer.entities.PhoneTransfer;
import com.bank.transfer.entities.Transfer;
import org.mapstruct.Mapper;
import org.mapstruct.ObjectFactory;
import org.mapstruct.SubclassMapping;

@Mapper(componentModel = "spring")
public interface TransferMapper {
    @SubclassMapping(source = PhoneTransferDto.class, target = PhoneTransfer.class)
    @SubclassMapping(source = AccountTransferDto.class, target = AccountTransfer.class)
    @SubclassMapping(source = CardTransferDto.class, target = CardTransfer.class)
    Transfer toEntity(TransferDto dto);

    @SubclassMapping(source = PhoneTransfer.class, target = PhoneTransferDto.class)
    @SubclassMapping(source = AccountTransfer.class, target = AccountTransferDto.class)
    @SubclassMapping(source = CardTransfer.class, target = CardTransferDto.class)
    TransferDto toDto(Transfer entity);

    @ObjectFactory
    default Transfer createEntity(TransferDto dto) {
        if (dto instanceof PhoneTransferDto) {
            return new PhoneTransfer();
        } else if (dto instanceof CardTransferDto) {
            return new CardTransfer();
        } else if (dto instanceof AccountTransferDto) {
            return new AccountTransfer();
        } else {
            throw new IllegalArgumentException("Unsupported DTO type: " + dto.getClass());
        }
    }

    @ObjectFactory
    default TransferDto createDto(Transfer entity) {
        if (entity instanceof PhoneTransfer) {
            return new PhoneTransferDto();
        } else if (entity instanceof CardTransfer) {
            return new CardTransferDto();
        } else if (entity instanceof AccountTransfer) {
            return new AccountTransferDto();
        } else {
            throw new IllegalArgumentException("Unsupported Entity type: " + entity.getClass());
        }
    }
}
