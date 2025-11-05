package com.example.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record BorrowReturnBookRequest(

        @Schema(description = "Provide either one of user Id or user email", example = "1")
        Long userId,

        @Schema(description = "Provide either one of user Id or user email", example = "john@hotmail.com")
        String userEmail
) {
    public BorrowReturnBookRequest {
        userEmail = userEmail != null ? userEmail.trim() : null;

        if (userId == null &&
                (userEmail == null || userEmail.isEmpty())) {
            throw new IllegalArgumentException("Either one of userId or userEmail must be provided");
        } else if (userId != null && userEmail != null && !userEmail.isEmpty()) {
            throw new IllegalArgumentException("Either one of userId or userEmail must be provided");
        }
    }
}
