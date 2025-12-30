package com.example.demo.controller;

import com.example.demo.dto.OptOutRequestDTO;
import com.example.demo.service.OptOutService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OptOutControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private OptOutService optOutService;

    @Test
    void givenValidPhoneNumber_whenOptOut_thenReturns204() throws Exception {
        // Given
        OptOutRequestDTO request = new OptOutRequestDTO("+15551234567");

        // When + Then
        mockMvc.perform(post("/optout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNoContent());

        verify(optOutService).optOut("+15551234567");
    }

    @Test
    void givenInvalidPhoneNumber_whenOptOut_thenReturns400() throws Exception {
        // Given (invalid phone number – assume validation exists)
        OptOutRequestDTO request = new OptOutRequestDTO("");

        // When + Then
        mockMvc.perform(post("/optout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    // -----------------------------------------
    // GET /optout
    // -----------------------------------------

    @Test
    void givenPhoneNumberOptedOut_whenCheckStatus_thenReturns200() throws Exception {
        // Given
        OptOutRequestDTO request = new OptOutRequestDTO("+15551234567");
        when(optOutService.isOptedOut("+15551234567")).thenReturn(true);

        // When + Then
        mockMvc.perform(get("/optout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    void givenPhoneNumberNotOptedOut_whenCheckStatus_thenReturns200() throws Exception {
        // Given
        OptOutRequestDTO request = new OptOutRequestDTO("+15551234567");
        when(optOutService.isOptedOut("+15551234567")).thenReturn(false);

        // When + Then
        mockMvc.perform(get("/optout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }
}
