package com.bank.antifraud.dto;

import com.bank.antifraud.enums.TransferType;
import jakarta.validation.Valid;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;

@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
@RequiredArgsConstructor
@Validated
public class SuspiciousPhoneTransferDto extends AbstractSuspiciousTransferDto {

    public SuspiciousPhoneTransferDto(Long id, Boolean isBlocked, Boolean isSuspicious,
                                     String blockedReason, String suspiciousReason,
                                     Long transferId, BigDecimal amount) {
        super(id, isBlocked, isSuspicious, blockedReason, suspiciousReason, transferId, amount);
    }

    public void setPhoneTransferId(@Valid Long phoneTransferId) {
        this.setTransferId(phoneTransferId);
    }

    public Long getPhoneTransferId() {
        return this.getTransferId();
    }

    @Override
    public TransferType getEntityType() {
        return TransferType.PHONE;
    }
}
