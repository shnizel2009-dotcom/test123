package com.bank.publicinfo.service.impl;

import com.bank.publicinfo.dto.BankDetailsDto;
import com.bank.publicinfo.entity.BankDetails;
import com.bank.publicinfo.mapper.BankDetailsMapper;
import com.bank.publicinfo.repository.BankDetailsRepository;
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
class BankDetailsServiceImplTest {

    @Mock
    private BankDetailsRepository bankDetailsRepository;

    @Mock
    private BankDetailsMapper bankDetailsMapper;

    @InjectMocks
    private BankDetailsServiceImpl bankDetailsService;

    private BankDetailsDto bankDetailsDto;
    private BankDetails bankDetails;

    @BeforeEach
    void setUp() {
        bankDetailsDto = new BankDetailsDto();
        bankDetailsDto.setId(1L);
        bankDetailsDto.setCity("Moscow");
        bankDetailsDto.setJointStockCompany("JSC Test");
        bankDetailsDto.setName("Test Bank");

        bankDetails = new BankDetails();
        bankDetails.setId(1L);
        bankDetails.setCity("Moscow");
        bankDetails.setJointStockCompany("JSC Test");
        bankDetails.setName("Test Bank");
    }

    @Test
    void addBankDetails_success() {
        when(bankDetailsMapper.toEntity(bankDetailsDto)).thenReturn(bankDetails);
        when(bankDetailsRepository.save(bankDetails)).thenReturn(bankDetails);
        when(bankDetailsMapper.toDto(bankDetails)).thenReturn(bankDetailsDto);

        BankDetailsDto result = bankDetailsService.addBankDetails(bankDetailsDto);

        assertNotNull(result);
        assertEquals(bankDetailsDto.getId(), result.getId());
        verify(bankDetailsRepository).save(bankDetails);
    }

    @Test
    void addBankDetails_validationFails() {
        bankDetailsDto.setCity(null);
        assertThrows(IllegalArgumentException.class, () -> bankDetailsService.addBankDetails(bankDetailsDto));
    }

    @Test
    void addBankDetails_repositoryThrowsException() {
        when(bankDetailsMapper.toEntity(bankDetailsDto)).thenReturn(bankDetails);
        when(bankDetailsRepository.save(bankDetails)).thenThrow(new RuntimeException("DB error"));
        assertThrows(RuntimeException.class, () -> bankDetailsService.addBankDetails(bankDetailsDto));
    }

    @Test
    void getAllBankDetails_success() {
        when(bankDetailsRepository.findAll()).thenReturn(List.of(bankDetails));
        when(bankDetailsMapper.toDtoList(List.of(bankDetails))).thenReturn(List.of(bankDetailsDto));

        List<BankDetailsDto> result = bankDetailsService.getAllBankDetails();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(bankDetailsDto.getId(), result.get(0).getId());
    }

    @Test
    void getAllBankDetails_emptyList() {
        when(bankDetailsRepository.findAll()).thenReturn(Collections.emptyList());
        when(bankDetailsMapper.toDtoList(Collections.emptyList())).thenReturn(Collections.emptyList());

        List<BankDetailsDto> result = bankDetailsService.getAllBankDetails();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getBankDetailsById_success() {
        when(bankDetailsRepository.findById(1L)).thenReturn(Optional.of(bankDetails));
        when(bankDetailsMapper.toDto(bankDetails)).thenReturn(bankDetailsDto);

        BankDetailsDto result = bankDetailsService.getBankDetailsById(1L);

        assertNotNull(result);
        assertEquals(bankDetailsDto.getId(), result.getId());
    }

    @Test
    void getBankDetailsById_notFound() {
        when(bankDetailsRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> bankDetailsService.getBankDetailsById(1L));
    }

    @Test
    void updateBankDetails_success() {
        when(bankDetailsRepository.findById(1L)).thenReturn(Optional.of(bankDetails));
        when(bankDetailsMapper.toEntity(bankDetailsDto)).thenReturn(bankDetails);
        when(bankDetailsRepository.save(bankDetails)).thenReturn(bankDetails);
        when(bankDetailsMapper.toDto(bankDetails)).thenReturn(bankDetailsDto);

        BankDetailsDto result = bankDetailsService.updateBankDetails(bankDetailsDto);

        assertNotNull(result);
        assertEquals(bankDetailsDto.getId(), result.getId());
        verify(bankDetailsRepository).save(bankDetails);
    }

    @Test
    void updateBankDetails_nullId() {
        bankDetailsDto.setId(null);
        assertThrows(IllegalArgumentException.class, () -> bankDetailsService.updateBankDetails(bankDetailsDto));
    }

    @Test
    void updateBankDetails_notFound() {
        when(bankDetailsRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> bankDetailsService.updateBankDetails(bankDetailsDto));
    }

    @Test
    void updateBankDetails_validationFails() {
        bankDetailsDto.setCity(null);
        assertThrows(IllegalArgumentException.class, () -> bankDetailsService.updateBankDetails(bankDetailsDto));
    }

    @Test
    void deleteBankDetails_success() {
        when(bankDetailsRepository.existsById(1L)).thenReturn(true);

        bankDetailsService.deleteBankDetails(1L);

        verify(bankDetailsRepository).deleteById(1L);
    }

    @Test
    void deleteBankDetails_notFound() {
        when(bankDetailsRepository.existsById(1L)).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> bankDetailsService.deleteBankDetails(1L));
    }
}