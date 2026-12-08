package ru.sdevo09.studyhub_backend.dto;



public record Channel(int id, boolean archived, boolean pinned, boolean topicPinned) {}
