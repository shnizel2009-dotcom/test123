package com.bank.account.kafka;

import com.bank.account.dto.AccountDto;
import com.bank.account.services.AccountService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AccountConsumerTest {

    @Mock
    private AccountService accountService;

    @InjectMocks
    private AccountConsumer accountConsumer;

    @Test
    void consumeCreateEvent() {
        final AccountDto accountDto = new AccountDto();
        final Long passportId = 1L;
        accountDto.setPassportId(passportId);

        accountConsumer.consumeCreateEvent(accountDto);

        verify(accountService).createAccount(accountDto);
    }

    @Test
    void consumeUpdateEvent() {
        final AccountDto accountDto = new AccountDto();
        accountDto.setId(1L);

        accountConsumer.consumeUpdateEvent(accountDto);

        verify(accountService).updateAccount(accountDto.getId(), accountDto);
    }

    @Test
    void consumeDeleteEvent() {
        final Long accountId = 1L;

        accountConsumer.consumeDeleteEvent(accountId);

        verify(accountService).deleteAccount(accountId);
    }

    @Test
    void exceptionHandling() {
        final AccountDto accountDto = new AccountDto();
        final Long passportId = 1L;
        accountDto.setPassportId(passportId);

        doThrow(new RuntimeException("Test exception")).when(accountService).createAccount(any(AccountDto.class));

        assertThrows(RuntimeException.class, () -> accountConsumer.consumeCreateEvent(accountDto));
        verify(accountService).createAccount(accountDto);
    }
}
