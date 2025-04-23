package com.bank.transfer.entities;

import com.bank.transfer.enums.OperationType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Audit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(length = 40)
    private String entityType;

    @NotNull
    @Enumerated(EnumType.STRING)
    private OperationType operationType;

    @NotNull
    private String createdBy;

    private String modifiedBy;

    @NotNull
    private Instant createdAt;

    private Instant modifiedAt;

    private String newEntityJson;

    @NotNull
    private String entityJson;
}
