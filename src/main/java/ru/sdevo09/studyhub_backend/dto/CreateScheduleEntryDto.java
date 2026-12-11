package ru.sdevo09.studyhub_backend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import ru.sdevo09.studyhub_backend.model.ScheduleEntry;

import java.time.LocalDate;
import java.time.LocalTime;

public record CreateScheduleEntryDto(@NotNull @Positive Integer groupId,
                                     @NotNull @Positive Integer subjectId,
                                     @NotNull @Positive Integer teacherId,
                                     @NotNull LocalTime start,
                                     @NotNull LocalTime end,
                                     @NotNull ScheduleEntry.LessonType lessonType,
                                     @Size(max = 30) String room,
                                     Short subgroup,
                                     @NotNull LocalDate date) {}
