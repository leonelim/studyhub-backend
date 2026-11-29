package ru.sdevo09.studyhub_backend.dto;

import ru.sdevo09.studyhub_backend.model.Note;

public record NoteDto(String content, Note.Priority priority) {}
