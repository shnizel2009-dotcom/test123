package com.bank.authorization.services;

import com.bank.authorization.dto.AuditDto;

public interface AuditService {

    void audit(AuditDto auditDto);

}
