package ru.sdevo09.studyhub_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import ru.sdevo09.studyhub_backend.model.Message;

import java.time.LocalDateTime;

public record MessageDto(
        Integer id,
        @NotNull @Positive Integer channelId,
        @NotNull Message.Priority priority,
        @NotBlank @Size(max = 16384) String text,
        LocalDateTime sentTime
) {}
