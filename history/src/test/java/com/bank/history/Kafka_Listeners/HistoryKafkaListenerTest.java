package com.bank.history.Kafka_Listeners;

import com.bank.history.DTO.HistoryDto;
import com.bank.history.Entities.History;
import com.bank.history.Exceptions.GlobalExceptionHandler;
import com.bank.history.Mappers.HistoryMapper;
import com.bank.history.Services.HistoryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.listener.ListenerExecutionFailedException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HistoryKafkaListenerTest {

    @Mock
    private HistoryService historyService;
    @Mock
    private HistoryMapper historyMapper;
    @Mock
    private HistoryKafkaProducer producer;
    @Mock
    private GlobalExceptionHandler handler;
    @InjectMocks
    private HistoryKafkaListener listener;

    @Test
    void consumeHistoryEventShouldSaveHistory() {
        final HistoryDto dto = new HistoryDto();
        final History entity = new History();
        when(historyMapper.toEntity(dto)).thenReturn(entity);
        listener.consumeHistoryEvent(dto);
        verify(historyService).save(entity);
    }

    @Test
    void consumeHistoryEventShouldHandleException() {
        final HistoryDto dto = new HistoryDto();
        when(historyMapper.toEntity(dto)).thenThrow(new RuntimeException("Test"));
        listener.consumeHistoryEvent(dto);
        verify(handler).handleError(any(), any(ListenerExecutionFailedException.class), isNull());
    }

    @Test
    void consumeHistoryRequestShouldSendResponse() {
        final HistoryDto dto = new HistoryDto();
        when(historyService.getHistoryById("1")).thenReturn(dto);
        listener.consumeHistoryRequest("1");
        verify(producer).sendHistoryResponse("1", dto);
    }

    @Test
    void consumeHistoryRequestShouldHandleException() {
        when(historyService.getHistoryById("1")).thenThrow(new RuntimeException("Test"));
        listener.consumeHistoryRequest("1");
        verify(handler).handleError(any(), any(ListenerExecutionFailedException.class), isNull());
    }
}
