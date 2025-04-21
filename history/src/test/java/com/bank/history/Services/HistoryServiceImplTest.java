package com.bank.history.Services;

import com.bank.history.DTO.HistoryDto;
import com.bank.history.Entities.History;
import com.bank.history.Kafka_Listeners.HistoryKafkaProducer;
import com.bank.history.Mappers.HistoryMapper;
import com.bank.history.Repositories.HistoryRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith({MockitoExtension.class})
class HistoryServiceImplTest {

    @Mock
    private HistoryRepository historyRepository;
    @Mock
    private HistoryKafkaProducer kafkaProducer;
    @Mock
    private HistoryMapper historyMapper;
    @InjectMocks
    private HistoryServiceImpl service;

    @Test
    void saveShouldReturnSavedEntity() {
        final History history = new History();
        when(historyRepository.save(history)).thenReturn(history);

        final History result = service.save(history);
        assertEquals(history, result);
    }

    @Test
    void getHistoryByIdShouldReturnDtoWhenFound() {
        final History history = new History();
        final HistoryDto dto = new HistoryDto();
        when(historyRepository.findById(1L)).thenReturn(Optional.of(history));
        when(historyMapper.toDto(history)).thenReturn(dto);

        final HistoryDto result = service.getHistoryById("1");
        assertEquals(dto, result);
    }

    @Test
    void getHistoryByIdShouldThrowValidationExceptionWhenIdInvalid() {
        assertThrows(ValidationException.class, () -> service.getHistoryById("abc"));
    }

    @Test
    void getHistoryByIdShouldThrowEntityNotFoundExceptionWhenNotFound() {
        when(historyRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.getHistoryById("99"));
    }

    @Test
    void publishHistoryResponseToKafkaShouldCallProducer() {
        final HistoryDto dto = new HistoryDto();
        service.publishHistoryResponseToKafka("1", dto);
        verify(kafkaProducer, times(1)).sendHistoryResponse("1", dto);
    }
}
