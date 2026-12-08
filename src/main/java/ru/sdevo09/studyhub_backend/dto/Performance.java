package ru.sdevo09.studyhub_backend.dto;

import java.util.List;

public record Performance(String period, double score, int completed, List<String> disciplines) {}
