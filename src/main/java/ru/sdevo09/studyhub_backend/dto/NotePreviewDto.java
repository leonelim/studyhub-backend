package ru.sdevo09.studyhub_backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema
public record NotePreviewDto(
        Integer id,
        @Schema(example = "Повторить физику")
        String title,
        @Schema(example = "вшцфшоувупктшьшпк")
        String preview,
        @Schema(example = "🦊")
        String emoji,
        boolean pinned,
        boolean topicPinned
) {}

