package ru.sdevo09.studyhub_backend.dto;

import java.util.List;
import java.util.UUID;

public record Assignment(UUID topic, List<Integer> ids) {}
