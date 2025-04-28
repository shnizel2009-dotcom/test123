package com.bank.publicinfo.service.impl;

import com.bank.publicinfo.dto.LicenseDto;
import com.bank.publicinfo.entity.License;
import com.bank.publicinfo.mapper.LicenseMapper;
import com.bank.publicinfo.repository.LicenseRepository;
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
class LicenseServiceImplTest {

    private static final Long LICENSE_ID = 1L;
    private static final byte[] PHOTO_DATA = "photoData".getBytes();

    @Mock
    private LicenseRepository licenseRepository;

    @Mock
    private LicenseMapper licenseMapper;

    @InjectMocks
    private LicenseServiceImpl licenseService;

    private LicenseDto licenseDto;
    private License license;

    @BeforeEach
    void setUp() {
        licenseDto = new LicenseDto();
        licenseDto.setId(LICENSE_ID);
        licenseDto.setPhoto(PHOTO_DATA);

        license = new License();
        license.setId(LICENSE_ID);
        license.setPhoto(PHOTO_DATA);
    }

    @Test
    void addLicense_success() {
        when(licenseMapper.toEntity(licenseDto)).thenReturn(license);
        when(licenseRepository.save(license)).thenReturn(license);
        when(licenseMapper.toDto(license)).thenReturn(licenseDto);

        LicenseDto result = licenseService.addLicense(licenseDto);

        assertNotNull(result);
        assertEquals(licenseDto.getId(), result.getId());
        verify(licenseRepository).save(license);
    }

    @Test
    void addLicense_validationFails() {
        licenseDto.setPhoto(null);
        assertThrows(IllegalArgumentException.class, () -> licenseService.addLicense(licenseDto));
        verifyNoInteractions(licenseRepository);
    }

    @Test
    void addLicense_repositoryThrowsException() {
        when(licenseMapper.toEntity(licenseDto)).thenReturn(license);
        when(licenseRepository.save(license)).thenThrow(new RuntimeException("DB error"));
        assertThrows(RuntimeException.class, () -> licenseService.addLicense(licenseDto));
    }

    @Test
    void getAllLicense_success() {
        when(licenseRepository.findAll()).thenReturn(List.of(license));
        when(licenseMapper.toDtoList(List.of(license))).thenReturn(List.of(licenseDto));

        List<LicenseDto> result = licenseService.getAllLicense();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(licenseDto.getId(), result.get(0).getId());
    }

    @Test
    void getAllLicense_emptyList() {
        when(licenseRepository.findAll()).thenReturn(Collections.emptyList());
        when(licenseMapper.toDtoList(Collections.emptyList())).thenReturn(Collections.emptyList());

        List<LicenseDto> result = licenseService.getAllLicense();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getLicenseById_success() {
        when(licenseRepository.findById(LICENSE_ID)).thenReturn(Optional.of(license));
        when(licenseMapper.toDto(license)).thenReturn(licenseDto);

        LicenseDto result = licenseService.getLicenseById(LICENSE_ID);

        assertNotNull(result);
        assertEquals(licenseDto.getId(), result.getId());
    }

    @Test
    void getLicenseById_notFound() {
        when(licenseRepository.findById(LICENSE_ID)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> licenseService.getLicenseById(LICENSE_ID));
        verify(licenseRepository).findById(LICENSE_ID);
        verifyNoMoreInteractions(licenseRepository);
    }

    @Test
    void updateLicense_success() {
        when(licenseRepository.findById(LICENSE_ID)).thenReturn(Optional.of(license));
        when(licenseMapper.toEntity(licenseDto)).thenReturn(license);
        when(licenseRepository.save(license)).thenReturn(license);
        when(licenseMapper.toDto(license)).thenReturn(licenseDto);

        LicenseDto result = licenseService.updateLicense(licenseDto);

        assertNotNull(result);
        assertEquals(licenseDto.getId(), result.getId());
        verify(licenseRepository).save(license);
    }

    @Test
    void updateLicense_nullId() {
        licenseDto.setId(null);
        assertThrows(IllegalArgumentException.class, () -> licenseService.updateLicense(licenseDto));
    }

    @Test
    void updateLicense_notFound() {
        when(licenseRepository.findById(LICENSE_ID)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> licenseService.updateLicense(licenseDto));
    }

    @Test
    void updateLicense_validationFails() {
        licenseDto.setPhoto(null);
        assertThrows(IllegalArgumentException.class, () -> licenseService.updateLicense(licenseDto));
    }

    @Test
    void deleteLicense_success() {
        when(licenseRepository.existsById(LICENSE_ID)).thenReturn(true);

        licenseService.deleteLicense(LICENSE_ID);

        verify(licenseRepository).deleteById(LICENSE_ID);
    }

    @Test
    void deleteLicense_notFound() {
        when(licenseRepository.existsById(LICENSE_ID)).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> licenseService.deleteLicense(LICENSE_ID));
    }
}
