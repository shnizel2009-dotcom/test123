package com.bank.transfer.mappers;

import com.bank.transfer.dto.AuditDto;
import com.bank.transfer.entities.Audit;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AuditMapper {
    Audit toEntity(AuditDto dto);
}
