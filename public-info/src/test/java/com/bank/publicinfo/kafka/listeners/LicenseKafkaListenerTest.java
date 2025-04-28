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

import static com.bank.publicinfo.kafka.listeners.LicenseKafkaListener.CREATE_RESPONSE_TOPIC;
import static com.bank.publicinfo.kafka.listeners.LicenseKafkaListener.DELETE_RESPONSE_TOPIC;
import static com.bank.publicinfo.kafka.listeners.LicenseKafkaListener.GET_RESPONSE_TOPIC;
import static com.bank.publicinfo.kafka.listeners.LicenseKafkaListener.UPDATE_RESPONSE_TOPIC;
import static com.bank.publicinfo.util.IdParserUtil.parseId;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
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

        ReflectionTestUtils.setField(listener, "createResponseTopic", CREATE_RESPONSE_TOPIC);
        ReflectionTestUtils.setField(listener, "updateResponseTopic", UPDATE_RESPONSE_TOPIC);
        ReflectionTestUtils.setField(listener, "deleteResponseTopic", DELETE_RESPONSE_TOPIC);
        ReflectionTestUtils.setField(listener, "getResponseTopic", GET_RESPONSE_TOPIC);
    }

    @Test
    void listenCreate_success() {
        when(licenseService.addLicense(licenseDto)).thenReturn(licenseDto);

        listener.listenCreate(licenseDto);

        verify(licenseService).addLicense(licenseDto);
        verify(kafkaProducer).sendMessage(CREATE_RESPONSE_TOPIC, licenseDto);
    }

    @Test
    void listenCreate_nullDto_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> listener.listenCreate(null));
        verifyNoInteractions(licenseService, kafkaProducer);
    }

    @Test
    void listenUpdate_success() {
        when(licenseService.updateLicense(licenseDto)).thenReturn(licenseDto);

        listener.listenUpdate(licenseDto);

        verify(licenseService).updateLicense(licenseDto);
        verify(kafkaProducer).sendMessage(UPDATE_RESPONSE_TOPIC, licenseDto);
    }

    @Test
    void listenUpdate_nullDto_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> listener.listenUpdate(null));
        verifyNoInteractions(licenseService, kafkaProducer);
    }

    @Test
    void listenDelete_success() {
        String message = "license:42:extra";
        try (MockedStatic<com.bank.publicinfo.util.IdParserUtil> mocked = mockStatic(com.bank.publicinfo.util.IdParserUtil.class)) {
            mocked.when(() -> parseId(message, "license")).thenReturn(42L);

            listener.listenDelete(message);

            verify(licenseService).deleteLicense(42L);
            verify(kafkaProducer).sendMessage(DELETE_RESPONSE_TOPIC, "Deleted license with id: 42");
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
            verify(kafkaProducer).sendMessage(GET_RESPONSE_TOPIC, licenseDto);
        }
    }
}