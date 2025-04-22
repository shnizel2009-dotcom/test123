package com.bank.transfer.services;

import com.bank.transfer.dto.AntiFraudTransferDto;
import com.bank.transfer.dto.TransferDto;
import com.bank.transfer.entities.Transfer;
import com.bank.transfer.kafka.producer.TransferProducer;
import com.bank.transfer.mappers.TransferMapper;
import com.bank.transfer.repositories.TransferRepositoryManager;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class TransferServiceImpl implements TransferService {

    private final TransferRepositoryManager transferRepositoryManager;
    private final TransferMapper transferMapper;
    private final TransferProducer transferProducer;

    @Override
    public void requestAntiFraud(TransferDto dto) {
        JpaRepository<Transfer, Long> repository = transferRepositoryManager.getRepository(dto.getEntityType());

        Transfer savedEntity = repository.save(transferMapper.toEntity(dto));
        AntiFraudTransferDto antiFraudTransferDto = new AntiFraudTransferDto();
        antiFraudTransferDto.setTransferId(savedEntity.getId());
        antiFraudTransferDto.setAmount(dto.getAmount());
        antiFraudTransferDto.setEntityType(dto.getEntityType());
        transferProducer.getAntiFraudCheckUp(antiFraudTransferDto);
    }

    @Override
    public void processTransfer(AntiFraudTransferDto dto) {
        JpaRepository<Transfer, Long> repository = transferRepositoryManager.getRepository(dto.getEntityType());
        if (dto.getIsSuspicious() || dto.getIsBlocked()) {
            log.error("Is suspicious or blocked");
            repository.deleteById(dto.getTransferId());
        } else {
            Transfer entity = repository.findById(dto.getTransferId()).orElseThrow(() ->
                    new EntityNotFoundException("Transfer not found"));
            switch (dto.getEntityType()) {
                case PHONE:
                    transferProducer.sendPhoneTransfer(transferMapper.toDto(entity));
                    break;
                case CARD:
                    transferProducer.sendCardTransfer(transferMapper.toDto(entity));
                    break;
                case ACCOUNT:
                    transferProducer.sendAccountTransfer(transferMapper.toDto(entity));
                    break;
            }
        }
    }
}
