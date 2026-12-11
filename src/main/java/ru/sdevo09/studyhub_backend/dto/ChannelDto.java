package ru.sdevo09.studyhub_backend.dto;

public record ChannelDto(
        int id,
        String title,
        String lastMessage,
        String name,
        String surname,
        String middleName,
        String subject,
        boolean archived,
        boolean pinned
) {}
