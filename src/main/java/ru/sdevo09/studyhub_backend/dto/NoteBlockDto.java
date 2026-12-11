package ru.sdevo09.studyhub_backend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record NoteBlockDto(Integer id,
                           @NotNull @PositiveOrZero Integer position,
                           @NotNull @Size(max = 100) String title,
                           @NotNull @Size(max = 16384) String text,
                           @Size(max = 10) String emoji) {}
