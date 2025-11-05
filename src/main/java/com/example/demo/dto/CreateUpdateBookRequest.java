package com.example.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record CreateUpdateBookRequest(
        @NotBlank(message = "ISBN number is required")
        @Schema(description = "Book ISBN number, cannot be blank", example = "1199235")
        String isbn,

        @NotBlank(message = "Title is required")
        @Schema(description = "Book Title, cannot be blank", example = "Ace")
        String title,

        @NotBlank(message = "Author is required")
        @Schema(description = "Book Author, cannot be blank", example = "Acer")
        String author
) {
    public CreateUpdateBookRequest {
        isbn = isbn != null ? isbn.trim() : null;
        title = title != null ? title.trim() : null;
        author = author != null ? author.trim() : null;
    }
}
