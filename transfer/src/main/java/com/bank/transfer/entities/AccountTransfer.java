package com.bank.transfer.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "account_transfer")
@NoArgsConstructor
@AllArgsConstructor
public class AccountTransfer extends Transfer {

    @NotNull
    @Column(unique = true)
    private Long accountNumber;
}
