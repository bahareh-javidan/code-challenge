package com.example.demo.controller;

import com.example.demo.dto.CreateMessageRequestDTO;
import com.example.demo.dto.MessageResponseDTO;
import com.example.demo.enums.MessageFormat;
import com.example.demo.enums.MessageStatus;
import com.example.demo.exception.MessageNotFoundException;
import com.example.demo.service.MessageService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MessageController.class)
class MessageControllerIT {
    private static final String PHONE_NUMBER = "+61412345678";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MessageService messageService;

    @Test
    void createMessage_WithValidRequest_ReturnsCreated() throws Exception {
        CreateMessageRequestDTO request = new CreateMessageRequestDTO(PHONE_NUMBER, "Test message", MessageFormat.SMS);

        MessageResponseDTO response = new MessageResponseDTO(1L, "Test message", PHONE_NUMBER, MessageStatus.PENDING.getDisplayName(), MessageFormat.SMS.name(), null, List.of());

        when(messageService.createMessage(any(CreateMessageRequestDTO.class))).thenReturn(response);

        mockMvc.perform(post("/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Message created successfully"))
                .andExpect(jsonPath("$.data.id").value(1L))
                .andExpect(jsonPath("$.data.content").value("Test message"))
                .andExpect(jsonPath("$.data.currentStatus").value("Pending"));
    }

    @Test
    void createMessage_WithInvalidRequest_ReturnsBadRequest() throws Exception {
        CreateMessageRequestDTO request = new CreateMessageRequestDTO("", "", MessageFormat.SMS);

        mockMvc.perform(post("/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getMessageStatusTrack_WithExistingId_ReturnsMessage() throws Exception {

        Long messageId = 1L;
        MessageResponseDTO response = new MessageResponseDTO(1L, "Test message", PHONE_NUMBER, MessageStatus.SENT.getDisplayName(), MessageFormat.SMS.name(), null, List.of());

        when(messageService.getMessage(messageId)).thenReturn(response);

        mockMvc.perform(get("/messages/{id}", messageId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Message found"))
                .andExpect(jsonPath("$.data.id").value(1L))
                .andExpect(jsonPath("$.data.content").value("Test message"))
                .andExpect(jsonPath("$.data.currentStatus").value("Sent"));
    }

    @Test
    void getMessageStatusTrack_WithNonExistingId_ReturnsNotFound() throws Exception {

        Long messageId = 999L;
        when(messageService.getMessage(messageId))
                .thenThrow(new MessageNotFoundException(messageId));

        mockMvc.perform(get("/messages/{id}", messageId))
                .andExpect(status().isNotFound());
    }

    @Test
    void createMessage_WithMissingContentType_ReturnsUnsupportedMediaType() throws Exception {

        CreateMessageRequestDTO request = new CreateMessageRequestDTO("", "", MessageFormat.SMS);


        mockMvc.perform(post("/messages")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void getMessageStatusTrack_WithInvalidIdFormat_ReturnsBadRequest() throws Exception {

        mockMvc.perform(get("/messages/{id}", "invalid"))
                .andExpect(status().isBadRequest());
    }
}