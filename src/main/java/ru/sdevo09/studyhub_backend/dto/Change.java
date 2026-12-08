package ru.sdevo09.studyhub_backend.dto;



public record Change(String id, String lessonId, long changedAt, String summary) {}
