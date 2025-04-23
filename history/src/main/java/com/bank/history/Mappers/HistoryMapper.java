package com.bank.history.Mappers;


import com.bank.history.DTO.HistoryDto;
import com.bank.history.Entities.History;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface HistoryMapper {

    HistoryDto toDto(History entity);

    History toEntity(HistoryDto dto);
}
