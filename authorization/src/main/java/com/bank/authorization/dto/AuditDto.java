package com.bank.authorization.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuditDto {

    @NotNull
    Long id;
    @NotNull
    String entityType;
    @NotNull
    String operationType;
    @NotNull
    String createdBy;
    @NotNull
    String modifiedBy;
    @NotNull
    OffsetDateTime createdAt;
    @NotNull
    OffsetDateTime modifiedAt;
    String newEntityJson;
    String entityJson;
}
