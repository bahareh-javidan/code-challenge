package com.example.demo.dto;

import java.time.Instant;

public record StatusHistoryDTO(
        String status,
        Instant timestamp
) {
}
