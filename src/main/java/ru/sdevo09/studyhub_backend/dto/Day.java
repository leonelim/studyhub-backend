package ru.sdevo09.studyhub_backend.dto;

import java.time.LocalDate;
import java.util.List;

public record Day(LocalDate date, List<ScheduleEntryDto> lessons) {}
