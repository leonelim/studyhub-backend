package ru.sdevo09.studyhub_backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

@Schema
public record NoteDto(
        @Schema(example = "1") Integer id,
        @Schema(example = "физика")
        @Size(max = 100) String title,
        @Schema(example = "повторить")
        @Size(max = 16384) String text,
                      @Schema(example = "\uD83E\uDD8A")
                      @Size(max = 10) String emoji,
                      @Schema(example = "1")
                      Integer lesson_id,
                      Integer topicId,
                      Boolean pinned,
                      Boolean topicPinned) {}
