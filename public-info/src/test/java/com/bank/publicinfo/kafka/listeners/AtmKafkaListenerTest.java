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
import static org.mockito.Mockito.when;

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

        ReflectionTestUtils.setField(listener, "createResponseTopic", "atm.create.response");
        ReflectionTestUtils.setField(listener, "updateResponseTopic", "atm.update.response");
        ReflectionTestUtils.setField(listener, "deleteResponseTopic", "atm.delete.response");
        ReflectionTestUtils.setField(listener, "getResponseTopic", "atm.get.response");
    }

    @Test
    void listenCreate_success() {
        when(atmService.addAtm(atmDto)).thenReturn(atmDto);

        listener.listenCreate(atmDto);

        verify(atmService).addAtm(atmDto);
        verify(kafkaProducer).sendMessage("atm.create.response", atmDto);
    }

    @Test
    void listenCreate_nullDto_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> listener.listenCreate(null));
    }

    @Test
    void listenUpdate_success() {
        when(atmService.updateAtm(atmDto)).thenReturn(atmDto);

        listener.listenUpdate(atmDto);

        verify(atmService).updateAtm(atmDto);
        verify(kafkaProducer).sendMessage("atm.update.response", atmDto);
    }

    @Test
    void listenUpdate_nullDto_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> listener.listenUpdate(null));
    }

    @Test
    void listenDelete_success() {
        String message = "atm:42:extra";
        try (MockedStatic<IdParserUtil> mocked = mockStatic(IdParserUtil.class)) {
            mocked.when(() -> IdParserUtil.parseId(message, "atm")).thenReturn(42L);

            listener.listenDelete(message);

            verify(atmService).deleteAtm(42L);
            verify(kafkaProducer).sendMessage("atm.delete.response", "Deleted ATM with id: 42");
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
            verify(kafkaProducer).sendMessage("atm.get.response", atmDto);
        }
    }
}
