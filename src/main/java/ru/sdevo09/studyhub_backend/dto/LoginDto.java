package ru.sdevo09.studyhub_backend.dto;

import jakarta.validation.constraints.Size;

public record LoginDto(
        String login,
        @Size(min= 8, message = "Password must be at least 8 characters long")
        String password) {}
