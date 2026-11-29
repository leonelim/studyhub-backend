package ru.sdevo09.studyhub_backend.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record ScheduleEntryPreviewDto(Integer id, String subject, LocalTime start, LocalTime end, LocalDate date) {}
