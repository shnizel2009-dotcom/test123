package com.bank.account;

import com.bank.account.dto.AccountDto;
import com.bank.account.entities.Account;
import com.bank.account.kafka.AccountProducer;
import com.bank.account.mappers.AccountMapper;
import com.bank.account.repositories.AccountRepository;
import com.bank.account.services.AccountServiceImpl;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class AccountServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private AccountMapper accountMapper;

    @Mock
    private AccountProducer accountProducer;

    @InjectMocks
    private AccountServiceImpl accountService;

    private final Long id = 1L;
    private final AccountDto accountDto1 = new AccountDto(1L, 123456L, 123L, 1L, BigDecimal.valueOf(1000), false, 1L);
    private final AccountDto accountDto2 = new AccountDto(1L, 123456L, 123L, 1L, BigDecimal.valueOf(1000), false, 1L);
    private final Account account1 = new Account(1L, 123456L, 123L, 1L, BigDecimal.valueOf(1000), false, 1L);
    private final Account account2 = new Account(1L, 123456L, 123L, 1L, BigDecimal.valueOf(1000), false, 1L);

    @Test
    void createAccount() {
        when(accountMapper.toEntity(accountDto1)).thenReturn(account1);
        when(accountRepository.save(account1)).thenReturn(account2);
        when(accountMapper.toDto(account2)).thenReturn(accountDto2);

        final AccountDto result = accountService.createAccount(accountDto1);

        assertNotNull(result);
        assertEquals(accountDto2, result);
        verify(accountProducer).sendCreateEvent(accountDto2);
    }

    @Test
    void updateAccount() {
        when(accountRepository.findById(id)).thenReturn(Optional.of(account1));
        when(accountRepository.save(account1)).thenReturn(account2);
        when(accountMapper.toDto(account2)).thenReturn(accountDto2);

        final AccountDto result = accountService.updateAccount(id, accountDto1);

        assertNotNull(result);
        assertEquals(accountDto2, result);
        verify(accountProducer).sendUpdateEvent(accountDto2);
    }

    @Test
    void updateAccountNotFound() {
        final AccountDto inputDto = new AccountDto();
        when(accountRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> accountService.updateAccount(id, inputDto));
    }

    @Test
    void deleteAccount() {
        when(accountRepository.existsById(id)).thenReturn(true);
        accountService.deleteAccount(id);
        verify(accountRepository).deleteById(id);
        verify(accountProducer).sendDeleteEvent(id);
    }

    @Test
    void deleteAccountNotFound() {
        when(accountRepository.existsById(id)).thenReturn(false);
        assertThrows(EntityNotFoundException.class, () -> accountService.deleteAccount(id));
        verify(accountRepository, never()).deleteById(id);
    }

    @Test
    void getAllAccounts() {
        when(accountRepository.findAll()).thenReturn(List.of(account1, account2));
        when(accountMapper.toListAccountDto(List.of(account1, account2))).thenReturn(List.of(accountDto1, accountDto2));
        final List<AccountDto> result = accountService.getAllAccounts();
        assertEquals(2, result.size());
        assertEquals(accountDto1, result.get(0));
        assertEquals(accountDto2, result.get(1));
    }
}
