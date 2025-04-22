package com.bank.publicinfo.service.impl;

import com.bank.publicinfo.dto.CertificateDto;
import com.bank.publicinfo.entity.Certificate;
import com.bank.publicinfo.mapper.CertificateMapper;
import com.bank.publicinfo.repository.CertificateRepository;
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
class CertificateServiceImplTest {

    @Mock
    private CertificateRepository certificateRepository;

    @Mock
    private CertificateMapper certificateMapper;

    @InjectMocks
    private CertificateServiceImpl certificateService;

    private CertificateDto certificateDto;
    private Certificate certificate;

    @BeforeEach
    void setUp() {
        certificateDto = new CertificateDto();
        certificateDto.setId(1L);
        certificateDto.setPhoto("photoData".getBytes());

        certificate = new Certificate();
        certificate.setId(1L);
        certificate.setPhoto("photoData".getBytes());
    }

    @Test
    void addCertificate_success() {
        when(certificateMapper.toEntity(certificateDto)).thenReturn(certificate);
        when(certificateRepository.save(certificate)).thenReturn(certificate);
        when(certificateMapper.toDto(certificate)).thenReturn(certificateDto);

        CertificateDto result = certificateService.addCertificate(certificateDto);

        assertNotNull(result);
        assertEquals(certificateDto.getId(), result.getId());
        verify(certificateRepository).save(certificate);
    }

    @Test
    void addCertificate_validationFails() {
        certificateDto.setPhoto(null);
        assertThrows(IllegalArgumentException.class, () -> certificateService.addCertificate(certificateDto));
    }

    @Test
    void addCertificate_repositoryThrowsException() {
        when(certificateMapper.toEntity(certificateDto)).thenReturn(certificate);
        when(certificateRepository.save(certificate)).thenThrow(new RuntimeException("DB error"));
        assertThrows(RuntimeException.class, () -> certificateService.addCertificate(certificateDto));
    }

    @Test
    void getAllCertificate_success() {
        when(certificateRepository.findAll()).thenReturn(List.of(certificate));
        when(certificateMapper.toDtoList(List.of(certificate))).thenReturn(List.of(certificateDto));

        List<CertificateDto> result = certificateService.getAllCertificate();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(certificateDto.getId(), result.get(0).getId());
    }

    @Test
    void getAllCertificate_emptyList() {
        when(certificateRepository.findAll()).thenReturn(Collections.emptyList());
        when(certificateMapper.toDtoList(Collections.emptyList())).thenReturn(Collections.emptyList());

        List<CertificateDto> result = certificateService.getAllCertificate();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getCertificateById_success() {
        when(certificateRepository.findById(1L)).thenReturn(Optional.of(certificate));
        when(certificateMapper.toDto(certificate)).thenReturn(certificateDto);

        CertificateDto result = certificateService.getCertificateById(1L);

        assertNotNull(result);
        assertEquals(certificateDto.getId(), result.getId());
    }

    @Test
    void getCertificateById_notFound() {
        when(certificateRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> certificateService.getCertificateById(1L));
    }

    @Test
    void updateCertificate_success() {
        when(certificateRepository.findById(1L)).thenReturn(Optional.of(certificate));
        when(certificateMapper.toEntity(certificateDto)).thenReturn(certificate);
        when(certificateRepository.save(certificate)).thenReturn(certificate);
        when(certificateMapper.toDto(certificate)).thenReturn(certificateDto);

        CertificateDto result = certificateService.updateCertificate(certificateDto);

        assertNotNull(result);
        assertEquals(certificateDto.getId(), result.getId());
        verify(certificateRepository).save(certificate);
    }

    @Test
    void updateCertificate_nullId() {
        certificateDto.setId(null);
        assertThrows(IllegalArgumentException.class, () -> certificateService.updateCertificate(certificateDto));
    }

    @Test
    void updateCertificate_notFound() {
        when(certificateRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> certificateService.updateCertificate(certificateDto));
    }

    @Test
    void updateCertificate_validationFails() {
        certificateDto.setPhoto(null);
        assertThrows(IllegalArgumentException.class, () -> certificateService.updateCertificate(certificateDto));
    }

    @Test
    void deleteCertificate_success() {
        when(certificateRepository.existsById(1L)).thenReturn(true);

        certificateService.deleteCertificate(1L);

        verify(certificateRepository).deleteById(1L);
    }

    @Test
    void deleteCertificate_notFound() {
        when(certificateRepository.existsById(1L)).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> certificateService.deleteCertificate(1L));
    }
}

