package com.bank.transfer.services;

import com.bank.transfer.entities.Audit;

public interface AuditService {
    void createAudit(String entityJson, String newEntityJson, Object entity);
    void updateAudit(String entityJson, String newEntityJson, Object entity);
    void saveAudit(Audit audit);
}
