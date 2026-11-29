package ru.sdevo09.studyhub_backend.dto;

import ru.sdevo09.studyhub_backend.model.ScheduleEntry;

import java.time.LocalDate;
import java.time.LocalTime;

public record ScheduleEntryDto(
        int id,
        String subject,
        LocalTime start,
        LocalTime end,
        String name,
        String surname,
        String middleName,
        ScheduleEntry.LessonType lessonType,
        String room,
        Integer subgroup,
        LocalDate date
) {}
