package com.bank.transfer.dto;

import com.bank.transfer.enums.OperationType;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AuditDto {
    Long id;

    @NotNull
    String entityType;

    @NotNull
    OperationType operationType;

    @NotNull
    String createdBy;

    String modifiedBy;

    @NotNull
    Instant createdAt;

    Instant modifiedAt;

    String newEntityJson;

    @NotNull
    String entityJson;
}
