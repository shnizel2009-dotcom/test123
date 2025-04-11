package com.bank.transfer.repositories;

import com.bank.transfer.entities.PhoneTransfer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PhoneTransferRepository extends JpaRepository<PhoneTransfer, Long> {
}
