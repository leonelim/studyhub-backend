package ru.sdevo09.studyhub_backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import ru.sdevo09.studyhub_backend.model.User;

@Schema
public record NotePreviewDto(
        Integer id,
        @Schema(example = "Повторить физику")
        String title,
        @Schema(example = "вшцфшоувупктшьшпк")
        String preview,
        @Schema(example = "🦊")
        String emoji,
        @Schema(example = "null")
        User.Role ownerRole, Integer lessonId, Integer topicId, Long updatedAt
) {}

