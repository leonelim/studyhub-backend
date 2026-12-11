package ru.sdevo09.studyhub_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateChannelDto(@NotNull @Positive Integer groupId,
                               @NotNull @Positive Integer subjectId,
                               @NotBlank @Size(max = 100) String title) {}
