package ru.sdevo09.studyhub_backend.dto;

import ru.sdevo09.studyhub_backend.model.User;

public record NoteDto(Integer id, String title, String content,
                      String emoji, User.Role ownerRole,
                      Integer lesson_id) {}
