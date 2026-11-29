package ru.sdevo09.studyhub_backend.dto;

import ru.sdevo09.studyhub_backend.model.Note;

public record NoteDto(Integer id, String title, String content,
                      String emoji, Note.Priority priority,
                      Integer lesson_id) {}
