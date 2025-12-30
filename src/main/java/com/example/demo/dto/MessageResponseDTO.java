package com.example.demo.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record MessageResponseDTO(
        Long id,
        String content,
        String phoneNumber,
        String currentStatus,
        String format,
        String carrier,
        List<StatusHistoryDTO> statusHistory) {
}
