package ru.sdevo09.studyhub_backend.dto;

import java.util.List;
import java.util.UUID;

public record Update(List<Integer> ids, Boolean archived, Boolean pinned, UUID scope) {}
