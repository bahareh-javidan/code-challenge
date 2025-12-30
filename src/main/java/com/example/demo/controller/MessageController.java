package com.example.demo.controller;

import com.example.demo.dto.CreateMessageRequestDTO;
import com.example.demo.dto.MessageResponseDTO;
import com.example.demo.dto.ResponseWrapper;
import com.example.demo.exception.MessageNotFoundException;
import com.example.demo.service.MessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/messages")
@Tag(name = "Messages", description = "APIs for sending and retrieving messages")
public class MessageController {
    private final MessageService messageService;

    @Operation(summary = "Send a message", description = "Creates and sends a new message")
    @ApiResponse(responseCode = "201", description = "MessageEntity created")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @PostMapping
    public ResponseEntity<ResponseWrapper<MessageResponseDTO>> createMessage(@Valid @RequestBody CreateMessageRequestDTO request) {
        MessageResponseDTO message = messageService.createMessage(request);
        ResponseWrapper<MessageResponseDTO> response = new ResponseWrapper<>("Message created successfully", message);
        return ResponseEntity.status(201).body(response);
    }

    @Operation(summary = "Get message status track", description = "Retrieves a message status track using its unique identifier")
    @ApiResponse(responseCode = "200", description = "Message found")
    @ApiResponse(responseCode = "404", description = "Message not found")
    @GetMapping("/{id}")
    public ResponseEntity<ResponseWrapper<MessageResponseDTO>> getMessageStatusTrack(
            @Parameter(description = "Unique identifier of the message", required = true, example = "12345")
            @PathVariable Long id
    ) {
        MessageResponseDTO responseDTO;
        ResponseWrapper<MessageResponseDTO> response;
        try {
            responseDTO = messageService.getMessage(id);
            response = new ResponseWrapper<>("Message found", responseDTO);
            return ResponseEntity.ok(response);
        } catch (MessageNotFoundException e) {
            response = new ResponseWrapper<>("Message not found, id: " + e.getMessageId(), null);
            return ResponseEntity.status(404).body(response);
        }
    }
}
