package com.bank.publicinfo.kafka.listeners;

import com.bank.publicinfo.dto.LicenseDto;
import com.bank.publicinfo.kafka.producers.LicenseKafkaProducer;
import com.bank.publicinfo.service.LicenseService;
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
class LicenseKafkaListenerTest {

    @Mock
    private LicenseService licenseService;

    @Mock
    private LicenseKafkaProducer kafkaProducer;

    @InjectMocks
    private LicenseKafkaListener listener;

    private LicenseDto licenseDto;

    @BeforeEach
    void setUp() {
        licenseDto = new LicenseDto();
        licenseDto.setId(1L);
        licenseDto.setPhoto("photoData".getBytes());

        ReflectionTestUtils.setField(listener, "createResponseTopic", "license.create.response");
        ReflectionTestUtils.setField(listener, "updateResponseTopic", "license.update.response");
        ReflectionTestUtils.setField(listener, "deleteResponseTopic", "license.delete.response");
        ReflectionTestUtils.setField(listener, "getResponseTopic", "license.get.response");
    }

    @Test
    void listenCreate_success() {
        when(licenseService.addLicense(licenseDto)).thenReturn(licenseDto);

        listener.listenCreate(licenseDto);

        verify(licenseService).addLicense(licenseDto);
        verify(kafkaProducer).sendMessage("license.create.response", licenseDto);
    }

    @Test
    void listenCreate_nullDto_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> listener.listenCreate(null));
    }

    @Test
    void listenUpdate_success() {
        when(licenseService.updateLicense(licenseDto)).thenReturn(licenseDto);

        listener.listenUpdate(licenseDto);

        verify(licenseService).updateLicense(licenseDto);
        verify(kafkaProducer).sendMessage("license.update.response", licenseDto);
    }

    @Test
    void listenUpdate_nullDto_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> listener.listenUpdate(null));
    }

    @Test
    void listenDelete_success() {
        String message = "license:42:extra";
        try (MockedStatic<com.bank.publicinfo.util.IdParserUtil> mocked = mockStatic(com.bank.publicinfo.util.IdParserUtil.class)) {
            mocked.when(() -> parseId(message, "license")).thenReturn(42L);

            listener.listenDelete(message);

            verify(licenseService).deleteLicense(42L);
            verify(kafkaProducer).sendMessage("license.delete.response", "Deleted license with id: 42");
        }
    }

    @Test
    void listenGet_success() {
        String message = "license:123:extra";
        try (MockedStatic<com.bank.publicinfo.util.IdParserUtil> mocked = mockStatic(com.bank.publicinfo.util.IdParserUtil.class)) {
            mocked.when(() -> parseId(message, "license")).thenReturn(123L);
            when(licenseService.getLicenseById(123L)).thenReturn(licenseDto);

            listener.listenGet(message);

            verify(licenseService).getLicenseById(123L);
            verify(kafkaProducer).sendMessage("license.get.response", licenseDto);
        }
    }
}