package ru.sdevo09.studyhub_backend.model;

public record Channel(
        int id,
        int teacherId,
        int groupId,
        int lastMessageId,
        String name
) {}
