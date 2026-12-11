package ru.sdevo09.studyhub_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChatTopicDto(Integer chatTopicId, @NotBlank @Size(max = 255) String name) {}
