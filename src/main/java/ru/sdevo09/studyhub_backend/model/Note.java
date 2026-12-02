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
    private User.Role ownerRole;
    private Integer lessonId;
    private Integer topicId;
    private Long updatedAt;
}
