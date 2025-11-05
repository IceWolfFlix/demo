package com.example.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CreateUpdateUserRequest(
        @NotBlank(message = "Name is required")
        @Schema(description = "User Name, cannot be blank", example = "John")
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        @Schema(description = "Unique User Email, cannot be blank", example = "john@hotmail.com")
        String email
) {
    public CreateUpdateUserRequest {
        name = name != null ? name.trim() : null;
        email = email != null ? email.trim() : null;
    }
}
