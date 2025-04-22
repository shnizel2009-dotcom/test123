package com.bank.publicinfo.kafka.listeners;

import com.bank.publicinfo.dto.CertificateDto;
import com.bank.publicinfo.kafka.producers.CertificateKafkaProducer;
import com.bank.publicinfo.service.CertificateService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static com.bank.publicinfo.util.IdParserUtil.parseId;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CertificateKafkaListenerTest {

    @Mock
    private CertificateService certificateService;

    @Mock
    private CertificateKafkaProducer kafkaProducer;

    @InjectMocks
    private CertificateKafkaListener listener;

    private CertificateDto certificateDto;

    @BeforeEach
    void setUp() {
        certificateDto = new CertificateDto();
        certificateDto.setId(1L);
        certificateDto.setPhoto("photoData".getBytes());

        ReflectionTestUtils.setField(listener, "createResponseTopic", "certificate.create.response");
        ReflectionTestUtils.setField(listener, "updateResponseTopic", "certificate.update.response");
        ReflectionTestUtils.setField(listener, "deleteResponseTopic", "certificate.delete.response");
        ReflectionTestUtils.setField(listener, "getResponseTopic", "certificate.get.response");
    }

    @Test
    void listenCreate_success() {
        when(certificateService.addCertificate(certificateDto)).thenReturn(certificateDto);

        listener.listenCreate(certificateDto);

        verify(certificateService).addCertificate(certificateDto);
        verify(kafkaProducer).sendMessage("certificate.create.response", certificateDto);
    }

    @Test
    void listenCreate_nullDto_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> listener.listenCreate(null));
    }

    @Test
    void listenUpdate_success() {
        when(certificateService.updateCertificate(certificateDto)).thenReturn(certificateDto);

        listener.listenUpdate(certificateDto);

        verify(certificateService).updateCertificate(certificateDto);
        verify(kafkaProducer).sendMessage("certificate.update.response", certificateDto);
    }

    @Test
    void listenUpdate_nullDto_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> listener.listenUpdate(null));
    }

    @Test
    void listenDelete_success() {
        String message = "certificate:42:extra";
        try (MockedStatic<com.bank.publicinfo.util.IdParserUtil> mocked = mockStatic(com.bank.publicinfo.util.IdParserUtil.class)) {
            mocked.when(() -> parseId(message, "certificate")).thenReturn(42L);

            listener.listenDelete(message);

            verify(certificateService).deleteCertificate(42L);
            verify(kafkaProducer).sendMessage("certificate.delete.response", "Deleted certificate with id: 42");
        }
    }

    @Test
    void listenGet_success() {
        String message = "certificate:123:extra";
        try (MockedStatic<com.bank.publicinfo.util.IdParserUtil> mocked = mockStatic(com.bank.publicinfo.util.IdParserUtil.class)) {
            mocked.when(() -> parseId(message, "certificate")).thenReturn(123L);
            when(certificateService.getCertificateById(123L)).thenReturn(certificateDto);

            listener.listenGet(message);

            verify(certificateService).getCertificateById(123L);
            verify(kafkaProducer).sendMessage("certificate.get.response", certificateDto);
        }
    }
}