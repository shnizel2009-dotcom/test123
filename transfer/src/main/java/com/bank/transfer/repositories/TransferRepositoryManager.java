package com.bank.transfer.repositories;

import com.bank.transfer.entities.Transfer;
import com.bank.transfer.enums.EntityType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.EnumMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class TransferRepositoryManager {

    private final AccountTransferRepository accountRepository;
    private final CardTransferRepository cardRepository;
    private final PhoneTransferRepository phoneRepository;
    private final Map<EntityType, JpaRepository<? extends Transfer, Long>> repositoryMap = new EnumMap<>(EntityType.class);

    @PostConstruct
    public void init() {
        repositoryMap.put(EntityType.ACCOUNT, accountRepository);
        repositoryMap.put(EntityType.CARD, cardRepository);
        repositoryMap.put(EntityType.PHONE, phoneRepository);
    }


    @SuppressWarnings("unchecked")
    public <T extends Transfer> JpaRepository<T, Long> getRepository(EntityType entityType) {
        JpaRepository<? extends Transfer, Long> repository = repositoryMap.get(entityType);
        return (JpaRepository<T, Long>) repository;
    }
}
