package com.bank.antifraud.services;

import com.bank.antifraud.dto.AbstractSuspiciousTransferDto;
import com.bank.antifraud.dto.AuditDto;
import com.bank.antifraud.dto.SuspiciousCardTransferDto;
import com.bank.antifraud.entities.Audit;
import com.bank.antifraud.enums.OperationType;
import com.bank.antifraud.kafka.producer.AuditProducer;
import com.bank.antifraud.mappers.AuditMapper;
import com.bank.antifraud.repositories.AuditRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AuditServiceTest {

    @Mock
    private AuditRepository auditRepository;
    @Mock
    private AuditMapper auditMapper;

    @Mock
    private ObjectMapper objectMapper;
    @Mock
    private AuditProducer auditProducer;

    @InjectMocks
    private AuditServiceImpl auditService;

    @Test
    public void testGetDtoById() {
        auditService.getDtoById(1L);
    }

    @Test
    public void testLogAudit() throws JsonProcessingException {

        AbstractSuspiciousTransferDto approvedTransferDto = createApprovedTransferDto();
        AuditDto approvedAuditDto = createAuditDto(approvedTransferDto);
        Audit approvedAudit = mock(Audit.class);

        when(auditMapper.toEntity(any(AuditDto.class))).thenReturn(approvedAudit);
        when(auditRepository.save(any(Audit.class))).thenReturn(approvedAudit);
        when(auditMapper.toDto(any(Audit.class))).thenReturn(approvedAuditDto);

        auditService.logAudit(approvedTransferDto);

        ArgumentCaptor<Audit> approvedAuditCaptor = ArgumentCaptor.forClass(Audit.class);
        ArgumentCaptor<AuditDto> approvedAuditDtoCaptor = ArgumentCaptor.forClass(AuditDto.class);

        verify(auditRepository).save(approvedAuditCaptor.capture());
        verify(auditMapper).toEntity(any(AuditDto.class));
        verify(auditMapper).toDto(approvedAudit);
        verify(auditProducer).sendAuditEvent(approvedAuditDtoCaptor.capture());
        assertThat(approvedAuditCaptor.getValue()).isNotNull();
        assertThat(approvedAuditDtoCaptor.getValue()).isNotNull();
        assertThat(approvedAuditDtoCaptor.getValue()).isEqualTo(approvedAuditDto);
        assertThat(approvedAuditCaptor.getValue()).isEqualTo(approvedAudit);
    }

    @Test
    public void testSetJsonCatchError() throws JsonProcessingException {
        AuditRepository repository = mock(AuditRepository.class);
        AuditMapper auditMapper = mock(AuditMapper.class);
        ObjectMapper objectMapper = mock(ObjectMapper.class);
        AuditProducer producer = mock(AuditProducer.class);
        AuditService serviceToTestSetJson = new AuditServiceImpl(
                repository, auditMapper, objectMapper, producer
        );
        AbstractSuspiciousTransferDto dto = new SuspiciousCardTransferDto();
        dto.setTransferId(1L);
        dto.setIsBlocked(false);
        when(objectMapper.writeValueAsString(any())).thenThrow(new JsonProcessingException("Mock serialization error") {
        });
        assertThrows(RuntimeException.class, () -> serviceToTestSetJson.logAudit(dto));
    }

    private AbstractSuspiciousTransferDto createApprovedTransferDto() {
        final AbstractSuspiciousTransferDto dto = new SuspiciousCardTransferDto();
        dto.setId(1L);
        dto.setTransferId(1L);
        dto.setAmount(BigDecimal.valueOf(100));
        dto.setBlockedReason("NotBlockedReason");
        dto.setSuspiciousReason("NotSuspiciousReason");
        dto.setIsBlocked(false);
        dto.setIsSuspicious(false);
        return dto;
    }

    private AbstractSuspiciousTransferDto createBlockedTransferDto() {
        final AbstractSuspiciousTransferDto dto = new SuspiciousCardTransferDto();
        dto.setId(2L);
        dto.setTransferId(2L);
        dto.setAmount(BigDecimal.valueOf(1001));
        dto.setBlockedReason("BlockedReason");
        dto.setSuspiciousReason("SuspiciousReason");
        dto.setIsBlocked(true);
        dto.setIsSuspicious(true);
        return dto;
    }

    private AuditDto createAuditDto(AbstractSuspiciousTransferDto dto) throws JsonProcessingException {
        final AuditDto auditDto = new AuditDto();
        auditDto.setEntityType(dto.getEntityType());
        auditDto.setOperationType(getOperationType(dto).name());
        auditDto.setTransferId(dto.getTransferId());
        auditDto.setCreatedBy("SYSTEM");
        auditDto.setModifiedBy("antifraud");
        auditDto.setCreatedAt(Timestamp.valueOf("2001-01-01 01:01:01"));
        auditDto.setModifiedAt(Timestamp.valueOf(LocalDateTime.now()));
        auditDto.setEntityJson("TEMP");
        auditDto.setNewEntityJson("NEW_TEMP");
        return auditDto;
    }

    private OperationType getOperationType(AbstractSuspiciousTransferDto dto) {
        if (dto.getIsBlocked()) {
            return OperationType.BLOCK;
        } else {
            return OperationType.APPROVE;
        }
    }

//    private void mockitoTestLogAudit(
//            AbstractSuspiciousTransferDto dto,
//            AuditDto auditDto,
//            Audit audit
//    ) throws JsonProcessingException {
//        verify(objectMapper).writeValueAsString(dto);
//        verify(auditMapper).toEntity(auditDto);
//        verify(auditRepository).save(audit);
//        verify(auditProducer).sendAuditEvent(auditDto);
//    }
}
