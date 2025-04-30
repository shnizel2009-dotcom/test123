package com.bank.antifraud.exception;

import com.bank.antifraud.controller.TestController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

@WebMvcTest(TestController.class)
@Import(GlobalExceptionHandler.class)
public class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testHandleValidationException() throws Exception {
        String message = "Validation failed";
        mockMvc.perform(MockMvcRequestBuilders.get("/test/validation")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.content().string(message));
    }

    @Test
    void testHandleIllegalStateException() throws Exception {
        String message = "Illegal state occurred";
        mockMvc.perform(MockMvcRequestBuilders.get("/test/illegal-state")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isConflict())
                .andExpect(MockMvcResultMatchers.content().string(message));
    }

    @Test
    void testHandleAccessDeniedException() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/test/access-denied")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isForbidden())
                .andExpect(MockMvcResultMatchers.content().string("Access denied"));
    }

    @Test
    void testHandleMethodNotAllowedException() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/test/method-not-allowed")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isMethodNotAllowed())
                .andExpect(MockMvcResultMatchers.content().string("Method is not allowed"));
    }

    @Test
    void testHandleGenericException() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/test/generic-error")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isInternalServerError())
                .andExpect(MockMvcResultMatchers.content().string("An unexpected error occurred"));
    }

    @Test
    void testHandleValidationExceptionWithCause() throws Exception {
        String message = "Validation with cause";
        mockMvc.perform(MockMvcRequestBuilders.get("/test/validation-with-cause")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.content().string(message));
    }
}
