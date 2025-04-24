package com.bank.transfer.services;

import com.bank.transfer.entities.Audit;

public interface AuditService {
    void createAudit(Object entity, Object newEntity);
    void updateAudit(Object entity, Object newEntity);
    void saveAudit(Audit audit);
}
