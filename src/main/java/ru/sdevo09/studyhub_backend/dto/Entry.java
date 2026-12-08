package ru.sdevo09.studyhub_backend.dto;

import java.util.List;

public record Entry(String title, String description, String emoji, Integer topic_id, Integer lesson_id, List<Block> blocks) {}
