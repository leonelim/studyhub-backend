package ru.sdevo09.studyhub_backend.dto;

public record NoteDto(String content, Priority priority) {
    public enum Priority {
        LOW, MEDIUM, HIGH
    }
}
