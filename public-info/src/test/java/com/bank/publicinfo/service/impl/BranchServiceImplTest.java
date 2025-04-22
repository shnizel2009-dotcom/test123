package com.bank.publicinfo.service.impl;

import com.bank.publicinfo.dto.BranchDto;
import com.bank.publicinfo.entity.Branch;
import com.bank.publicinfo.mapper.BranchMapper;
import com.bank.publicinfo.repository.BranchRepository;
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
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BranchServiceImplTest {

    private static final Long BRANCH_ID = 1L;

    @Mock
    private BranchRepository branchRepository;

    @Mock
    private BranchMapper branchMapper;

    @InjectMocks
    private BranchServiceImpl branchService;

    private BranchDto branchDto;
    private Branch branch;

    @BeforeEach
    void setUp() {
        branchDto = new BranchDto();
        branchDto.setId(BRANCH_ID);
        branchDto.setAddress("Test Address");
        branchDto.setCity("Test City");

        branch = new Branch();
        branch.setId(BRANCH_ID);
        branch.setAddress("Test Address");
        branch.setCity("Test City");
    }

    @Test
    void addBranch_success() {
        when(branchMapper.toEntity(branchDto)).thenReturn(branch);
        when(branchRepository.save(branch)).thenReturn(branch);
        when(branchMapper.toDto(branch)).thenReturn(branchDto);

        BranchDto result = branchService.addBranch(branchDto);

        assertNotNull(result);
        assertEquals(branchDto.getId(), result.getId());
        verify(branchRepository).save(branch);
    }

    @Test
    void addBranch_validationFails() {
        branchDto.setAddress(null);
        assertThrows(IllegalArgumentException.class, () -> branchService.addBranch(branchDto));
        verifyNoInteractions(branchRepository);
    }

    @Test
    void addBranch_repositoryThrowsException() {
        when(branchMapper.toEntity(branchDto)).thenReturn(branch);
        when(branchRepository.save(branch)).thenThrow(new RuntimeException("DB error"));
        assertThrows(RuntimeException.class, () -> branchService.addBranch(branchDto));
    }

    @Test
    void getAllBranch_success() {
        when(branchRepository.findAll()).thenReturn(List.of(branch));
        when(branchMapper.toDtoList(List.of(branch))).thenReturn(List.of(branchDto));

        List<BranchDto> result = branchService.getAllBranch();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(branchDto.getId(), result.get(0).getId());
    }

    @Test
    void getAllBranch_emptyList() {
        when(branchRepository.findAll()).thenReturn(Collections.emptyList());
        when(branchMapper.toDtoList(Collections.emptyList())).thenReturn(Collections.emptyList());

        List<BranchDto> result = branchService.getAllBranch();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getBranchById_success() {
        when(branchRepository.findById(BRANCH_ID)).thenReturn(Optional.of(branch));
        when(branchMapper.toDto(branch)).thenReturn(branchDto);

        BranchDto result = branchService.getBranchById(BRANCH_ID);

        assertNotNull(result);
        assertEquals(branchDto.getId(), result.getId());
    }

    @Test
    void getBranchById_notFound() {
        when(branchRepository.findById(BRANCH_ID)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> branchService.getBranchById(BRANCH_ID));
        verify(branchRepository).findById(BRANCH_ID);
        verifyNoMoreInteractions(branchRepository);
    }

    @Test
    void updateBranch_success() {
        when(branchRepository.findById(BRANCH_ID)).thenReturn(Optional.of(branch));
        when(branchMapper.toEntity(branchDto)).thenReturn(branch);
        when(branchRepository.save(branch)).thenReturn(branch);
        when(branchMapper.toDto(branch)).thenReturn(branchDto);

        BranchDto result = branchService.updateBranch(branchDto);

        assertNotNull(result);
        assertEquals(branchDto.getId(), result.getId());
        verify(branchRepository).save(branch);
    }

    @Test
    void updateBranch_nullId() {
        branchDto.setId(null);
        assertThrows(IllegalArgumentException.class, () -> branchService.updateBranch(branchDto));
    }

    @Test
    void updateBranch_notFound() {
        when(branchRepository.findById(BRANCH_ID)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> branchService.updateBranch(branchDto));
    }

    @Test
    void updateBranch_validationFails() {
        branchDto.setAddress(null);
        assertThrows(IllegalArgumentException.class, () -> branchService.updateBranch(branchDto));
    }

    @Test
    void deleteBranch_success() {
        when(branchRepository.existsById(BRANCH_ID)).thenReturn(true);

        branchService.deleteBranch(BRANCH_ID);

        verify(branchRepository).deleteById(BRANCH_ID);
    }

    @Test
    void deleteBranch_notFound() {
        when(branchRepository.existsById(BRANCH_ID)).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> branchService.deleteBranch(BRANCH_ID));
    }
}
