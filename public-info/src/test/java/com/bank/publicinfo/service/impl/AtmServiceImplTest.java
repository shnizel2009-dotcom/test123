package com.bank.publicinfo.service.impl;

import com.bank.publicinfo.dto.AtmDto;
import com.bank.publicinfo.entity.Atm;
import com.bank.publicinfo.mapper.AtmMapper;
import com.bank.publicinfo.repository.AtmRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AtmServiceImplTest {

    private static final Long ATM_ID = 1L;

    @Mock
    private AtmRepository atmRepository;

    @Mock
    private AtmMapper atmMapper;

    @InjectMocks
    private AtmServiceImpl atmService;

    private AtmDto atmDto;
    private Atm atm;

    @BeforeEach
    void setUp() {
        atmDto = new AtmDto();
        atmDto.setId(ATM_ID);
        atmDto.setAddress("Test Address");

        atm = new Atm();
        atm.setId(ATM_ID);
        atm.setAddress("Test Address");
    }

    @Test
    void testAddAtm() {
        when(atmMapper.toEntity(atmDto)).thenReturn(atm);
        when(atmRepository.save(atm)).thenReturn(atm);
        when(atmMapper.toDto(atm)).thenReturn(atmDto);

        AtmDto result = atmService.addAtm(atmDto);

        assertNotNull(result);
        assertEquals(atmDto.getId(), result.getId());
        assertEquals(atmDto.getAddress(), result.getAddress());
        verify(atmRepository, times(1)).save(atm);
    }

    @Test
    void testAddAtm_WithNullAddress_ThrowsException() {
        atmDto.setAddress(null);

        assertThrows(IllegalArgumentException.class, () -> atmService.addAtm(atmDto));
        verifyNoInteractions(atmRepository);
    }

    @Test
    void testGetAllAtm() {
        when(atmRepository.findAll()).thenReturn(List.of(atm));
        when(atmMapper.toDtoList(List.of(atm))).thenReturn(List.of(atmDto));

        List<AtmDto> result = atmService.getAllAtm();

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
    }

    @Test
    void testGetAtmById() {
        when(atmRepository.findById(ATM_ID)).thenReturn(Optional.of(atm));
        when(atmMapper.toDto(atm)).thenReturn(atmDto);

        AtmDto result = atmService.getAtmById(ATM_ID);

        assertNotNull(result);
        assertEquals(atmDto.getId(), result.getId());
        verify(atmRepository, times(1)).findById(ATM_ID);
    }

    @Test
    void testGetAtmById_NotFound() {
        when(atmRepository.findById(ATM_ID)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> atmService.getAtmById(ATM_ID));
    }

    @Test
    void testUpdateAtm() {
        when(atmRepository.findById(ATM_ID)).thenReturn(Optional.of(atm));
        when(atmMapper.toEntity(atmDto)).thenReturn(atm);
        when(atmRepository.save(atm)).thenReturn(atm);
        when(atmMapper.toDto(atm)).thenReturn(atmDto);

        AtmDto result = atmService.updateAtm(atmDto);

        assertNotNull(result);
        assertEquals(atmDto.getId(), result.getId());
        assertEquals(atmDto.getAddress(), result.getAddress());
        verify(atmRepository, times(1)).findById(ATM_ID);
        verify(atmRepository, times(1)).save(atm);
    }

    @Test
    void testUpdateAtm_AtmNotFound() {
        when(atmRepository.findById(ATM_ID)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> atmService.updateAtm(atmDto));
    }

    @Test
    void testDeleteAtm() {
        when(atmRepository.existsById(ATM_ID)).thenReturn(true);

        atmService.deleteAtm(ATM_ID);

        verify(atmRepository, times(1)).deleteById(ATM_ID);
    }

    @Test
    void testDeleteAtm_NotFound() {
        when(atmRepository.existsById(ATM_ID)).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> atmService.deleteAtm(ATM_ID));
    }

    @Test
    void testUpdateAtm_NullId_ThrowsException() {
        atmDto.setId(null);
        assertThrows(IllegalArgumentException.class, () -> atmService.updateAtm(atmDto));
    }

    @Test
    void testUpdateAtm_NullAddress_ThrowsException() {
        atmDto.setAddress(null);
        assertThrows(IllegalArgumentException.class, () -> atmService.updateAtm(atmDto));
    }

    @Test
    void testAddAtm_RepositoryThrowsException() {
        when(atmMapper.toEntity(atmDto)).thenReturn(atm);
        when(atmRepository.save(atm)).thenThrow(new RuntimeException("DB error"));
        assertThrows(RuntimeException.class, () -> atmService.addAtm(atmDto));
    }
}
