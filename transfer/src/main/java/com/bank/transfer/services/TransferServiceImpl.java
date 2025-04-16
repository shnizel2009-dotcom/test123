package com.bank.transfer.services;

import com.bank.transfer.dto.AccountTransferDto;
import com.bank.transfer.dto.AntiFraudTransferDto;
import com.bank.transfer.dto.CardTransferDto;
import com.bank.transfer.dto.PhoneTransferDto;
import com.bank.transfer.dto.TransferDto;
import com.bank.transfer.entities.AccountTransfer;
import com.bank.transfer.entities.CardTransfer;
import com.bank.transfer.entities.PhoneTransfer;
import com.bank.transfer.enums.EntityType;
import com.bank.transfer.exceptions.DatabaseException;
import com.bank.transfer.kafka.producer.TransferProducer;
import com.bank.transfer.mappers.TransferMapper;
import com.bank.transfer.repositories.AccountTransferRepository;
import com.bank.transfer.repositories.CardTransferRepository;
import com.bank.transfer.repositories.PhoneTransferRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.core.KafkaProducerException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class TransferServiceImpl implements TransferService {

    private final PhoneTransferRepository phoneTransferRepository;
    private final CardTransferRepository cardTransferRepository;
    private final AccountTransferRepository accountTransferRepository;
    private final TransferMapper transferMapper;
    private final TransferProducer transferProducer;

    @Override
    public void processTransfer(AntiFraudTransferDto dto) {
        if (dto.getIsSuspicious() || dto.getIsBlocked()) {
            log.error("Is suspicious or blocked");
        } else if (dto.getEntityType().equals(EntityType.PHONE.toString())) {
            PhoneTransfer phoneTransfer = phoneTransferRepository.findById(dto.getTransferId()).orElseThrow(
                    () -> new EntityNotFoundException("Phone transfer not found")
            );
            try {
                phoneTransferRepository.save(phoneTransfer);
            } catch (DataIntegrityViolationException e) {
                throw new DatabaseException("Error saving phone transfer.", e);
            }
            try {
                transferProducer.sendPhoneTransfer(transferMapper.toDto(phoneTransfer));
            } catch (KafkaProducerException e) {
                log.error("Error sending phone transfer.", e);
                throw new RuntimeException(e);
            }
        } else if (dto.getEntityType().equals(EntityType.CARD.toString())) {
            CardTransfer cardTransfer = cardTransferRepository.findById(dto.getTransferId()).orElseThrow(
                    () -> new EntityNotFoundException("Card transfer not found")
            );
            try {
                cardTransferRepository.save(cardTransfer);
            } catch (DataIntegrityViolationException e) {
                throw new DatabaseException("Error saving card transfer.", e);
            }
            try {
                transferProducer.sendCardTransfer(transferMapper.toDto(cardTransfer));
            } catch (KafkaProducerException e) {
                log.error("Error sending card transfer.", e);
                throw new RuntimeException(e);
            }
        } else {
            AccountTransfer accountTransfer = accountTransferRepository.findById(dto.getTransferId()).orElseThrow(
                    () -> new EntityNotFoundException("Account transfer not found")
            );
            try {
                accountTransferRepository.save(accountTransfer);
            } catch (DataIntegrityViolationException e) {
                throw new RuntimeException("Error saving account transfer.", e);
            }
            try {
                transferProducer.sendAccountTransfer(transferMapper.toDto(accountTransfer));
            } catch (KafkaProducerException e) {
                log.error("Error sending account transfer.", e);
                throw new RuntimeException(e);
            }
        }
    }

    @Override
    public void requestAntiFraud(TransferDto dto) {
        Long savedId;
        if (dto.getEntityType().equals(EntityType.PHONE)) {
            PhoneTransfer phoneTransfer = transferMapper.toEntity((PhoneTransferDto) dto);
            phoneTransferRepository.save(phoneTransfer);
            savedId = phoneTransfer.getId();
        } else if (dto.getEntityType().equals(EntityType.CARD)) {
            CardTransfer cardTransfer = transferMapper.toEntity((CardTransferDto) dto);
            cardTransferRepository.save(cardTransfer);
            savedId = cardTransfer.getId();
        } else {
            AccountTransfer accountTransfer = transferMapper.toEntity((AccountTransferDto) dto);
            accountTransferRepository.save(accountTransfer);
            savedId = accountTransfer.getId();
        }
        AntiFraudTransferDto antiFraudTransferDto = new AntiFraudTransferDto();
        antiFraudTransferDto.setTransferId(savedId);
        antiFraudTransferDto.setAmount(dto.getAmount());
        antiFraudTransferDto.setEntityType(dto.getEntityType().toString());
        transferProducer.getAntiFraudCheckUp(antiFraudTransferDto);
    }
}
