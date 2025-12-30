package com.example.demo.dto;

import com.example.demo.enums.MessageFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateMessageRequestDTO(

        @NotBlank(message = "Destination number is required")
        @Pattern(
                regexp = "^(" +
                        "\\+?61\\d{9}" +        // AU - always 9 digits
                        "|" +
                        "\\+?64\\d{8,9}" +      // NZ - can accept 8 to 9 digits
                        "|" +
                        "\\+?[1-9]\\d{7,14}" +  // Global
                        ")$",
                message = "Destination number must be a valid AU (+61) or NZ (+64) number"
        )
        String destinationNumber,

        @NotBlank(message = "Message content is required")
        @Size(max = 160, message = "Message content must not exceed 160 characters")
        String content,

        @NotNull(message = "Message Format is required")
        MessageFormat format
) {
}
