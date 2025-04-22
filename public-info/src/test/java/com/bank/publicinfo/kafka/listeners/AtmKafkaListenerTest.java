package com.bank.publicinfo.kafka.listeners;

import com.bank.publicinfo.dto.AtmDto;
import com.bank.publicinfo.kafka.producers.AtmKafkaProducer;
import com.bank.publicinfo.service.AtmService;
import com.bank.publicinfo.util.IdParserUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static com.bank.publicinfo.kafka.listeners.AtmKafkaListener.CREATE_RESPONSE_TOPIC;
import static com.bank.publicinfo.kafka.listeners.AtmKafkaListener.UPDATE_RESPONSE_TOPIC;
import static com.bank.publicinfo.kafka.listeners.AtmKafkaListener.DELETE_RESPONSE_TOPIC;
import static com.bank.publicinfo.kafka.listeners.AtmKafkaListener.GET_RESPONSE_TOPIC;

@ExtendWith(MockitoExtension.class)
class AtmKafkaListenerTest {

    @Mock
    private AtmService atmService;

    @Mock
    private AtmKafkaProducer kafkaProducer;

    @InjectMocks
    private AtmKafkaListener listener;

    private AtmDto atmDto;

    @BeforeEach
    void setUp() {
        atmDto = new AtmDto();
        atmDto.setId(1L);
        atmDto.setAddress("Test Address");

        ReflectionTestUtils.setField(listener, "createResponseTopic", CREATE_RESPONSE_TOPIC);
        ReflectionTestUtils.setField(listener, "updateResponseTopic", UPDATE_RESPONSE_TOPIC);
        ReflectionTestUtils.setField(listener, "deleteResponseTopic", DELETE_RESPONSE_TOPIC);
        ReflectionTestUtils.setField(listener, "getResponseTopic", GET_RESPONSE_TOPIC);
    }

    @Test
    void listenCreate_success() {
        when(atmService.addAtm(atmDto)).thenReturn(atmDto);

        listener.listenCreate(atmDto);

        verify(atmService).addAtm(atmDto);
        verify(kafkaProducer).sendMessage(CREATE_RESPONSE_TOPIC, atmDto);
    }

    @Test
    void listenCreate_nullDto_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> listener.listenCreate(null));
        verifyNoInteractions(atmService, kafkaProducer);
    }

    @Test
    void listenUpdate_success() {
        when(atmService.updateAtm(atmDto)).thenReturn(atmDto);

        listener.listenUpdate(atmDto);

        verify(atmService).updateAtm(atmDto);
        verify(kafkaProducer).sendMessage(UPDATE_RESPONSE_TOPIC, atmDto);
    }

    @Test
    void listenUpdate_nullDto_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> listener.listenUpdate(null));
        verifyNoInteractions(atmService, kafkaProducer);
    }

    @Test
    void listenDelete_success() {
        String message = "atm:42:extra";
        try (MockedStatic<IdParserUtil> mocked = mockStatic(IdParserUtil.class)) {
            mocked.when(() -> IdParserUtil.parseId(message, "atm")).thenReturn(42L);

            listener.listenDelete(message);

            verify(atmService).deleteAtm(42L);
            verify(kafkaProducer).sendMessage(DELETE_RESPONSE_TOPIC, "Deleted ATM with id: 42");
        }
    }

    @Test
    void listenGet_success() {
        String message = "atm:123:extra";
        try (MockedStatic<IdParserUtil> mocked = mockStatic(IdParserUtil.class)) {
            mocked.when(() -> IdParserUtil.parseId(message, "atm")).thenReturn(123L);
            when(atmService.getAtmById(123L)).thenReturn(atmDto);

            listener.listenGet(message);

            verify(atmService).getAtmById(123L);
            verify(kafkaProducer).sendMessage(GET_RESPONSE_TOPIC, atmDto);
        }
    }
}
