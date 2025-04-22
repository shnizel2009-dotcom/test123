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

import static com.bank.publicinfo.util.IdParserUtil.parseId;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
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

        ReflectionTestUtils.setField(listener, "createResponseTopic", "branch.create.response");
        ReflectionTestUtils.setField(listener, "updateResponseTopic", "branch.update.response");
        ReflectionTestUtils.setField(listener, "deleteResponseTopic", "branch.delete.response");
        ReflectionTestUtils.setField(listener, "getResponseTopic", "branch.get.response");
    }

    @Test
    void listenCreate_success() {
        when(branchService.addBranch(branchDto)).thenReturn(branchDto);

        listener.listenCreate(branchDto);

        verify(branchService).addBranch(branchDto);
        verify(kafkaProducer).sendMessage("branch.create.response", branchDto);
    }

    @Test
    void listenCreate_nullDto_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> listener.listenCreate(null));
    }

    @Test
    void listenUpdate_success() {
        when(branchService.updateBranch(branchDto)).thenReturn(branchDto);

        listener.listenUpdate(branchDto);

        verify(branchService).updateBranch(branchDto);
        verify(kafkaProducer).sendMessage("branch.update.response", branchDto);
    }

    @Test
    void listenUpdate_nullDto_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> listener.listenUpdate(null));
    }

    @Test
    void listenDelete_success() {
        String message = "branch:42:extra";
        try (MockedStatic<com.bank.publicinfo.util.IdParserUtil> mocked = mockStatic(com.bank.publicinfo.util.IdParserUtil.class)) {
            mocked.when(() -> parseId(message, "branch")).thenReturn(42L);

            listener.listenDelete(message);

            verify(branchService).deleteBranch(42L);
            verify(kafkaProducer).sendMessage("branch.delete.response", "Deleted branch with id: 42");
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
            verify(kafkaProducer).sendMessage("branch.get.response", branchDto);
        }
    }
}
