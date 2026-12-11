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
    private String text;
    private String emoji;
    private Integer lessonId;
    private Integer topicId;
    private boolean pinned;
    private boolean topicPinned;
}
