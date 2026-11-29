package ru.sdevo09.studyhub_backend.dto;

import ru.sdevo09.studyhub_backend.model.Note;

public record NotePreviewDto(String title, String preview, String emoji, Note.Priority priority) {}
