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
    private Integer id;
    private Integer userId;
    private String title;
    private String content;
    private String emoji;
    private Priority priority;
    private Integer lessonId;
    public enum Priority {
        LOW, MEDIUM, HIGH
    }
}
