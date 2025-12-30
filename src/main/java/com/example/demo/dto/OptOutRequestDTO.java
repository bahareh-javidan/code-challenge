package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class OptOutRequestDTO {

    @NotBlank(message = "Phone number cannot be blank")
    @Size(min = 1, max = 12, message = "Phone number size must be smaller than 13 digits")
    @Pattern(
            regexp = "^(" +
                    "\\+?61\\d{9}" +        // AU
                    "|" +
                    "\\+?64\\d{8,9}" +      // NZ
                    "|" +
                    "\\+?[1-9]\\d{7,14}" +  // Global
                    ")$",
            message = "Phone number must be AU, NZ, or valid global number"
    )
    private String phoneNumber;

}
