package com.bank.account;

import com.bank.account.dto.AccountDto;
import com.bank.account.kafka.AccountProducer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AccountProducerTest {

    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;

    @InjectMocks
    private AccountProducer accountProducer;

    @Test
    void sendCreateEvent() {
        final AccountDto accountDto = new AccountDto();
        accountProducer.sendCreateEvent(accountDto);
        verify(kafkaTemplate).send(eq("account.create"), eq(accountDto));
    }

    @Test
    void sendUpdateEvent() {
        final AccountDto accountDto = new AccountDto();
        accountProducer.sendUpdateEvent(accountDto);
        verify(kafkaTemplate).send(eq("account.update"), eq(accountDto));
    }

    @Test
    void sendDeleteEvent() {
        final Long accountId = 1L;
        accountProducer.sendDeleteEvent(accountId);
        verify(kafkaTemplate).send(eq("account.delete"), eq(accountId));
    }
}
