package ru.sdevo09.studyhub_backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import ru.sdevo09.studyhub_backend.model.User;

@Schema
public record NoteDto(
        @Schema(example = "1") Integer id,
        @Schema(example = "физика")
        String title,
        @Schema(example = "повторить")
        String content,
                      @Schema(example = "\uD83E\uDD8A")
                      String emoji,
        @Schema(example = "STUDENT")
        User.Role ownerRole,
                      @Schema(example = "1")
                      Integer lesson_id,
        @Schema(example = "null") TopicDto topicDto, LessonContext lessonContext) {
    public record LessonContext(String title, String date, String room) {}
}
