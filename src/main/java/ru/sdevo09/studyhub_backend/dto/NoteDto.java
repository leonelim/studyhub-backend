package ru.sdevo09.studyhub_backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import ru.sdevo09.studyhub_backend.model.User;

@Schema
public record NoteDto(
        @Schema(example = "1") Integer id,
        @Schema(example = "физика")
        String title,
        @Schema(example = "повторить")
        String text,
                      @Schema(example = "\uD83E\uDD8A")
                      String emoji,
                      @Schema(example = "1")
                      Integer lesson_id) {}
