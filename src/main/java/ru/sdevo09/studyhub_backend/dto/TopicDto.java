package ru.sdevo09.studyhub_backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record TopicDto(
        Integer id,
        Integer userId,
        String title
) {
}
