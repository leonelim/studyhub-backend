package ru.sdevo09.studyhub_backend.model;

import java.time.LocalDateTime;

public record Message(
        int id,
        int channelId,
        Note.Priority priority,
        String text,
        LocalDateTime sentTime
) {}
