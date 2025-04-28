package com.bank.publicinfo.kafka.listeners;

import com.bank.publicinfo.dto.BranchDto;
import com.bank.publicinfo.kafka.producers.BranchKafkaProducer;
import com.bank.publicinfo.service.BranchService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static com.bank.publicinfo.kafka.listeners.BranchKafkaListener.CREATE_RESPONSE_TOPIC;
import static com.bank.publicinfo.kafka.listeners.BranchKafkaListener.DELETE_RESPONSE_TOPIC;
import static com.bank.publicinfo.kafka.listeners.BranchKafkaListener.GET_RESPONSE_TOPIC;
import static com.bank.publicinfo.kafka.listeners.BranchKafkaListener.UPDATE_RESPONSE_TOPIC;
import static com.bank.publicinfo.util.IdParserUtil.parseId;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BranchKafkaListenerTest {

    @Mock
    private BranchService branchService;

    @Mock
    private BranchKafkaProducer kafkaProducer;

    @InjectMocks
    private BranchKafkaListener listener;

    private BranchDto branchDto;

    @BeforeEach
    void setUp() {
        branchDto = new BranchDto();
        branchDto.setId(1L);
        branchDto.setAddress("Test Address");
        branchDto.setCity("Test City");

        ReflectionTestUtils.setField(listener, "createResponseTopic", CREATE_RESPONSE_TOPIC);
        ReflectionTestUtils.setField(listener, "updateResponseTopic", UPDATE_RESPONSE_TOPIC);
        ReflectionTestUtils.setField(listener, "deleteResponseTopic", DELETE_RESPONSE_TOPIC);
        ReflectionTestUtils.setField(listener, "getResponseTopic", GET_RESPONSE_TOPIC);
    }

    @Test
    void listenCreate_success() {
        when(branchService.addBranch(branchDto)).thenReturn(branchDto);

        listener.listenCreate(branchDto);

        verify(branchService).addBranch(branchDto);
        verify(kafkaProducer).sendMessage(CREATE_RESPONSE_TOPIC, branchDto);
    }

    @Test
    void listenCreate_nullDto_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> listener.listenCreate(null));
        verifyNoInteractions(branchService, kafkaProducer);
    }

    @Test
    void listenUpdate_success() {
        when(branchService.updateBranch(branchDto)).thenReturn(branchDto);

        listener.listenUpdate(branchDto);

        verify(branchService).updateBranch(branchDto);
        verify(kafkaProducer).sendMessage(UPDATE_RESPONSE_TOPIC, branchDto);
    }

    @Test
    void listenUpdate_nullDto_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> listener.listenUpdate(null));
        verifyNoInteractions(branchService, kafkaProducer);
    }

    @Test
    void listenDelete_success() {
        String message = "branch:42:extra";
        try (MockedStatic<com.bank.publicinfo.util.IdParserUtil> mocked = mockStatic(com.bank.publicinfo.util.IdParserUtil.class)) {
            mocked.when(() -> parseId(message, "branch")).thenReturn(42L);

            listener.listenDelete(message);

            verify(branchService).deleteBranch(42L);
            verify(kafkaProducer).sendMessage(DELETE_RESPONSE_TOPIC, "Deleted branch with id: 42");
        }
    }

    @Test
    void listenGet_success() {
        String message = "branch:123:extra";
        try (MockedStatic<com.bank.publicinfo.util.IdParserUtil> mocked = mockStatic(com.bank.publicinfo.util.IdParserUtil.class)) {
            mocked.when(() -> parseId(message, "branch")).thenReturn(123L);
            when(branchService.getBranchById(123L)).thenReturn(branchDto);

            listener.listenGet(message);

            verify(branchService).getBranchById(123L);
            verify(kafkaProducer).sendMessage(GET_RESPONSE_TOPIC, branchDto);
        }
    }
}
