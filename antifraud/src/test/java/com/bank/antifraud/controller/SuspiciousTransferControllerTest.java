package com.bank.antifraud.controller;

import com.bank.antifraud.dto.TransferAntiFraudDto;
import com.bank.antifraud.exception.ValidationException;
import com.bank.antifraud.services.SuspiciousTransferService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SuspiciousTransferController.class)
class SuspiciousTransferControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SuspiciousTransferService suspiciousTransferService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createTransfer_shouldReturnOk_whenServiceSucceeds() throws Exception {
        TransferAntiFraudDto dto = new TransferAntiFraudDto();
        mockMvc.perform(post("/transfers/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(content().string(""));
    }

    @Test
    void createTransfer_shouldReturnBadRequest_whenServiceThrowsValidationException() throws Exception {
        TransferAntiFraudDto dto = new TransferAntiFraudDto();
        doThrow(new ValidationException("Invalid transfer")).when(suspiciousTransferService)
                .createSuspiciousTransfer(Mockito.any());
        mockMvc.perform(post("/transfers/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Error: Invalid transfer"));
    }
}
