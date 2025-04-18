package com.bank.account;

import com.bank.account.dto.AuditDto;
import com.bank.account.entities.Audit;
import com.bank.account.mappers.AuditMapper;
import com.bank.account.repositories.AuditRepository;
import com.bank.account.services.AuditServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuditServiceImplTest {

    @Mock
    private AuditRepository auditRepository;

    @Mock
    private AuditMapper auditMapper;

    @InjectMocks
    private AuditServiceImpl auditService;

    private final AuditDto auditDto = new AuditDto();
    private final Audit audit = new Audit();
    private final String entityType = "ACCOUNT";
    private final String operationType = "CREATE";

    @Test
    void saveAudit() {
        auditDto.setEntityType(entityType);
        auditDto.setOperationType(operationType);
        when(auditMapper.toEntity(auditDto)).thenReturn(audit);
        when(auditRepository.save(audit)).thenReturn(audit);
        auditService.saveAudit(auditDto);
        verify(auditRepository).save(audit);
    }

    @Test
    void saveAuditNullDto() {
        assertThrows(IllegalArgumentException.class, () -> auditService.saveAudit(null));
        verifyNoInteractions(auditRepository);
    }

    @Test
    void saveAuditNullEntityType() {
        auditDto.setOperationType(operationType);
        assertThrows(IllegalArgumentException.class, () -> auditService.saveAudit(auditDto));
        verifyNoInteractions(auditRepository);
    }

    @Test
    void saveAuditNullOperationType() {
        auditDto.setEntityType(entityType);
        assertThrows(IllegalArgumentException.class, () -> auditService.saveAudit(auditDto));
        verifyNoInteractions(auditRepository);
    }
}
