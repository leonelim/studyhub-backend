package ru.sdevo09.studyhub_backend.dto;

import ru.sdevo09.studyhub_backend.model.Message;

import java.time.LocalDateTime;

public record MessageDto(
        Integer id,
        int channelId,
        Message.Priority priority,
        String text,
        LocalDateTime sentTime, String author, String role, String avatarUrl
) {}
