package com.bank.transfer.dto;

import com.bank.transfer.operation_type.OperationType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AuditDto {
    Long id;

    String entityType;

    OperationType operationType;

    String createdBy;

    String modifiedBy;

    Instant createdAt;

    Instant modifiedAt;

    String newEntityJson;

    String entityJson;
}
