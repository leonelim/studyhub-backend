package ru.sdevo09.studyhub_backend.dto;

import ru.sdevo09.studyhub_backend.model.User;

public record NotePreviewDto(String title, String preview, String emoji, User.Role ownerRole) {}
