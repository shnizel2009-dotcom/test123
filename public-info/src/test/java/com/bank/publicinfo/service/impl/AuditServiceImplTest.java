package com.bank.publicinfo.service.impl;

import com.bank.publicinfo.dto.AuditDto;
import com.bank.publicinfo.entity.Audit;
import com.bank.publicinfo.enums.OperationType;
import com.bank.publicinfo.mapper.AuditMapper;
import com.bank.publicinfo.repository.AuditRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuditServiceImplTest {

    @Mock
    private AuditRepository auditRepository;

    @Mock
    private AuditMapper auditMapper;

    @InjectMocks
    private AuditServiceImpl auditService;

    private AuditDto auditDto;
    private Audit audit;

    @BeforeEach
    void setUp() {
        auditDto = new AuditDto();
        auditDto.setId(1L);
        auditDto.setEntityType("Bank");
        auditDto.setOperationType("CREATE");
        auditDto.setCreatedBy("user");
        auditDto.setEntityJson("{}");

        audit = new Audit();
        audit.setId(1L);
        audit.setEntityType("Bank");
        audit.setOperationType(OperationType.valueOf("CREATE"));
        audit.setCreatedBy("user");
        audit.setEntityJson("{}");
    }

    @Test
    void addAudit_success() {
        when(auditMapper.toEntity(auditDto)).thenReturn(audit);
        when(auditRepository.save(audit)).thenReturn(audit);
        when(auditMapper.toDto(audit)).thenReturn(auditDto);

        AuditDto result = auditService.addAudit(auditDto);

        assertNotNull(result);
        assertEquals(auditDto.getId(), result.getId());
        verify(auditRepository).save(audit);
    }

    @Test
    void addAudit_validationFails() {
        auditDto.setEntityType(null);
        assertThrows(IllegalArgumentException.class, () -> auditService.addAudit(auditDto));
    }

    @Test
    void addAudit_repositoryThrowsException() {
        when(auditMapper.toEntity(auditDto)).thenReturn(audit);
        when(auditRepository.save(audit)).thenThrow(new RuntimeException("DB error"));
        assertThrows(RuntimeException.class, () -> auditService.addAudit(auditDto));
    }

    @Test
    void getAllAudits_success() {
        when(auditRepository.findAll()).thenReturn(List.of(audit));
        when(auditMapper.toDtoList(List.of(audit))).thenReturn(List.of(auditDto));

        List<AuditDto> result = auditService.getAllAudits();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(auditDto.getId(), result.get(0).getId());
    }

    @Test
    void getAllAudits_emptyList() {
        when(auditRepository.findAll()).thenReturn(Collections.emptyList());
        when(auditMapper.toDtoList(Collections.emptyList())).thenReturn(Collections.emptyList());

        List<AuditDto> result = auditService.getAllAudits();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getAuditById_success() {
        when(auditRepository.findById(1L)).thenReturn(Optional.of(audit));
        when(auditMapper.toDto(audit)).thenReturn(auditDto);

        AuditDto result = auditService.getAuditById(1L);

        assertNotNull(result);
        assertEquals(auditDto.getId(), result.getId());
    }

    @Test
    void getAuditById_notFound() {
        when(auditRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> auditService.getAuditById(1L));
    }

    @Test
    void updateAudit_success() {
        when(auditRepository.findById(1L)).thenReturn(Optional.of(audit));
        when(auditMapper.toEntity(auditDto)).thenReturn(audit);
        when(auditRepository.save(audit)).thenReturn(audit);
        when(auditMapper.toDto(audit)).thenReturn(auditDto);

        AuditDto result = auditService.updateAudit(auditDto);

        assertNotNull(result);
        assertEquals(auditDto.getId(), result.getId());
        verify(auditRepository).save(audit);
    }

    @Test
    void updateAudit_nullId() {
        auditDto.setId(null);
        assertThrows(IllegalArgumentException.class, () -> auditService.updateAudit(auditDto));
    }

    @Test
    void updateAudit_notFound() {
        when(auditRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> auditService.updateAudit(auditDto));
    }

    @Test
    void updateAudit_validationFails() {
        auditDto.setEntityType(null);
        assertThrows(IllegalArgumentException.class, () -> auditService.updateAudit(auditDto));
    }
}