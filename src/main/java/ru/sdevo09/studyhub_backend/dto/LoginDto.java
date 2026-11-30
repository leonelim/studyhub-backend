package ru.sdevo09.studyhub_backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Log in using email and password")
public record LoginDto(
        @Email
        @NotBlank
        @Schema(example = "student@gmail.com")
        String email,
        @Size(min= 8, message = "Password must be at least 8 characters long")
        @Schema(example = "12345678")
        String password) {}
