package ru.sdevo09.studyhub_backend.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class Note {
    private int id;
    private int userId;
    private String content;
    private Priority priority;
    public enum Priority {
        LOW, MEDIUM, HIGH
    }
}
