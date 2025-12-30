package com.example.demo.controller;

import com.example.demo.dto.OptOutRequestDTO;
import com.example.demo.dto.ResponseWrapper;
import com.example.demo.service.OptOutService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/optout")
public class OptOutController {
    private final OptOutService optOutService;

    /**
     * POST /optout
     * Register a phone number as opted out.
     */
    @Operation(summary = "Opt out phone number", description = "Registers a phone number as opted out from receiving messages")
    @ApiResponse(responseCode = "204", description = "Phone number opted out")
    @ApiResponse(responseCode = "400", description = "Invalid phone number")
    @PostMapping
    public ResponseEntity<Void> optOut(
            @Parameter(description = "Phone number to opt out", required = true, example = "+15551234567")
            @Valid @RequestBody OptOutRequestDTO requestDTO) {
        optOutService.optOut(requestDTO.getPhoneNumber());
        return ResponseEntity.noContent().build();
    }

    /**
     * Optional: GET /optout
     * Check if phone number is opted out.
     */
    @Operation(summary = "Get opt out status", description = "Returns the opt out status for a phone number")
    @ApiResponse(responseCode = "200", description = "Phone number opted out status")
    @GetMapping
    public ResponseEntity<ResponseWrapper<Boolean>> isOptedOut(@Valid @RequestBody OptOutRequestDTO requestDTO) {
        boolean optedOut = optOutService.isOptedOut(requestDTO.getPhoneNumber());

        String message;
        if (optedOut) {
            message = "Phone number is in optout";
        } else {
            message = "Phone number is NOT in optout";
        }
        ResponseWrapper<Boolean> response = new ResponseWrapper<>(message, null);
        return ResponseEntity.ok(response);
    }
}
