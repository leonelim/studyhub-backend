package ru.sdevo09.studyhub_backend.model;

import java.time.LocalDateTime;

public record Message(
        Integer id,
        Integer channelId,
        Priority priority,
        String text,
        LocalDateTime sentTime
) {
    public enum Priority {
        LOW, MEDIUM, HIGH
    }
}
