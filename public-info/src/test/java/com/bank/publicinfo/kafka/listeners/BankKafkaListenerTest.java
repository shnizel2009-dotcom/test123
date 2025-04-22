package com.bank.publicinfo.kafka.listeners;

import com.bank.publicinfo.dto.BankDetailsDto;
import com.bank.publicinfo.kafka.producers.BankKafkaProducer;
import com.bank.publicinfo.service.BankDetailsService;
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
class BankKafkaListenerTest {

    @Mock
    private BankDetailsService bankDetailsService;

    @Mock
    private BankKafkaProducer kafkaProducer;

    @InjectMocks
    private BankKafkaListener listener;

    private BankDetailsDto bankDetailsDto;

    @BeforeEach
    void setUp() {
        bankDetailsDto = new BankDetailsDto();
        bankDetailsDto.setId(1L);
        bankDetailsDto.setCity("Moscow");
        bankDetailsDto.setJointStockCompany("Test JSC");
        bankDetailsDto.setName("Test Bank");

        ReflectionTestUtils.setField(listener, "createResponseTopic", "bank.create.response");
        ReflectionTestUtils.setField(listener, "updateResponseTopic", "bank.update.response");
        ReflectionTestUtils.setField(listener, "deleteResponseTopic", "bank.delete.response");
        ReflectionTestUtils.setField(listener, "getResponseTopic", "bank.get.response");
    }

    @Test
    void listenCreate_success() {
        when(bankDetailsService.addBankDetails(bankDetailsDto)).thenReturn(bankDetailsDto);

        listener.listenCreate(bankDetailsDto);

        verify(bankDetailsService).addBankDetails(bankDetailsDto);
        verify(kafkaProducer).sendMessage("bank.create.response", bankDetailsDto);
    }

    @Test
    void listenCreate_nullDto_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> listener.listenCreate(null));
    }

    @Test
    void listenUpdate_success() {
        when(bankDetailsService.updateBankDetails(bankDetailsDto)).thenReturn(bankDetailsDto);

        listener.listenUpdate(bankDetailsDto);

        verify(bankDetailsService).updateBankDetails(bankDetailsDto);
        verify(kafkaProducer).sendMessage("bank.update.response", bankDetailsDto);
    }

    @Test
    void listenUpdate_nullDto_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> listener.listenUpdate(null));
    }

    @Test
    void listenDelete_success() {
        String message = "bank:42:extra";
        try (MockedStatic<com.bank.publicinfo.util.IdParserUtil> mocked = mockStatic(com.bank.publicinfo.util.IdParserUtil.class)) {
            mocked.when(() -> parseId(message, "bank")).thenReturn(42L);

            listener.listenDelete(message);

            verify(bankDetailsService).deleteBankDetails(42L);
            verify(kafkaProducer).sendMessage("bank.delete.response", "Deleted bank with id: 42");
        }
    }

    @Test
    void listenGet_success() {
        String message = "bank:123:extra";
        try (MockedStatic<com.bank.publicinfo.util.IdParserUtil> mocked = mockStatic(com.bank.publicinfo.util.IdParserUtil.class)) {
            mocked.when(() -> parseId(message, "bank")).thenReturn(123L);
            when(bankDetailsService.getBankDetailsById(123L)).thenReturn(bankDetailsDto);

            listener.listenGet(message);

            verify(bankDetailsService).getBankDetailsById(123L);
            verify(kafkaProducer).sendMessage("bank.get.response", bankDetailsDto);
        }
    }
}
