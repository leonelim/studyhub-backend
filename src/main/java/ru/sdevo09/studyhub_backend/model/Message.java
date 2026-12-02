package ru.sdevo09.studyhub_backend.model;

import java.time.LocalDateTime;

public record Message(
        Integer id,
        int channelId,
        Priority priority,
        String text,
        LocalDateTime sentTime, String author, String role
) {
    public enum Priority {
        LOW, MEDIUM, HIGH
    }
}
