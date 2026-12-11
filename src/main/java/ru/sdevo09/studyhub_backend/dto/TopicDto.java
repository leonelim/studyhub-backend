package ru.sdevo09.studyhub_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TopicDto(
        Integer id,
        Integer userId,
        @NotBlank @Size(max = 100) String title
) {
}
