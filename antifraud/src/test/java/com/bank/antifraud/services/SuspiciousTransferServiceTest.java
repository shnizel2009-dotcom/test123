package com.bank.antifraud.services;

import com.bank.antifraud.dto.AbstractSuspiciousTransferDto;
import com.bank.antifraud.dto.SuspiciousTransferDtoFactory;
import com.bank.antifraud.dto.TransferAntiFraudDto;
import com.bank.antifraud.entities.AbstractSuspiciousTransfer;
import com.bank.antifraud.exception.ValidationException;
import com.bank.antifraud.kafka.producer.SuspiciousTransferProducer;
import com.bank.antifraud.mappers.SuspiciousTransferMapper;
import com.bank.antifraud.repositories.SuspiciousTransferRepositoryManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.repository.JpaRepository;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class SuspiciousTransferServiceTest {

    @Mock
    private SuspiciousTransferRepositoryManager repositoryManager;
    @Mock
    private SuspiciousTransferDtoFactory dtoFactory;
    @Mock
    private SuspiciousTransferProducer producer;
    @Mock
    private SuspiciousTransferMapper mapper;
    @Mock
    private AbstractSuspiciousTransfer entity;
    @InjectMocks
    private SuspiciousTransferServiceImpl service;
    private final BigDecimal[] currentAmount = new BigDecimal[1];
    private TransferAntiFraudDto blockedKafkaDto;
    private TransferAntiFraudDto approvedKafkaDto;
    private JpaRepository<AbstractSuspiciousTransfer, Long> repository;

    @BeforeEach
    void setUp() {
        repository = mock(JpaRepository.class);
        when(repository.existsById(any())).thenReturn(false);
        when(repositoryManager.getRepository(any())).thenReturn(repository);

        blockedKafkaDto = new TransferAntiFraudDto();
        blockedKafkaDto.setAmount(BigDecimal.valueOf(1001));
        approvedKafkaDto = new TransferAntiFraudDto();
        approvedKafkaDto.setAmount(BigDecimal.valueOf(100));
        
        service = new SuspiciousTransferServiceImpl(
                repositoryManager,
                dtoFactory,
                producer,
                mapper
        );
    }

    @Test
    public void testCreateSuspiciousTransfer() {

        var blockedSuspiciousTransferDto = mock(AbstractSuspiciousTransferDto.class);
        when(blockedSuspiciousTransferDto.getIsBlocked()).thenReturn(true);
        var approvedSuspiciousTransferDto = mock(AbstractSuspiciousTransferDto.class);
        when(approvedSuspiciousTransferDto.getIsBlocked()).thenReturn(false);

        when(dtoFactory.createSuspiciousTransferDto(any()))
                .thenAnswer(invocation -> {
                    if (currentAmount[0].compareTo(BigDecimal.valueOf(1000)) > 0) {
                        return blockedSuspiciousTransferDto;
                    } else {
                        return approvedSuspiciousTransferDto;
                    }
                });

        when(mapper.toDto(any())).thenReturn(blockedSuspiciousTransferDto);
        when(mapper.toEntity(any())).thenReturn(entity);
        doNothing().when(entity).syncIdWithTransferId();

        currentAmount[0] = approvedKafkaDto.getAmount();
        service.createSuspiciousTransfer(approvedKafkaDto);
        verify(repository, times(1)).save(any(AbstractSuspiciousTransfer.class));
        verify(producer, times(1)).sendApprovedEvent(any(TransferAntiFraudDto.class));

        currentAmount[0] = blockedKafkaDto.getAmount();
        service.createSuspiciousTransfer(blockedKafkaDto);
        verify(repository, times(1)).save(any(AbstractSuspiciousTransfer.class));
        verify(producer, times(1)).sendApprovedEvent(any(TransferAntiFraudDto.class));
    }

    @Test
    public void testExistsByIdException() {
        Long existingTransferId = 999L;
        TransferAntiFraudDto kafkaDto = new TransferAntiFraudDto();
        kafkaDto.setTransferId(existingTransferId);
        when(repository.existsById(existingTransferId)).thenReturn(true);
        assertThrows(ValidationException.class, () -> service.createSuspiciousTransfer(kafkaDto));
    }
}
