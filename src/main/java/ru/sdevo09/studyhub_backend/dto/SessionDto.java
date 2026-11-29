package ru.sdevo09.studyhub_backend.dto;

import java.time.LocalDateTime;

public record SessionDto(int userId, LocalDateTime expiresAt) {
}
