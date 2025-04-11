package com.bank.transfer.services;

import com.bank.transfer.dto.AntiFraudTransferDto;
import com.bank.transfer.dto.TransferDto;

public interface TransferService {
    void processTransfer(AntiFraudTransferDto transferDto);

    void requestAntiFraud(TransferDto transferDto);
}
