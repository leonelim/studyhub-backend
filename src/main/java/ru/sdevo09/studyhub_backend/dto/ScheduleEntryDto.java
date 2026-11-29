package ru.sdevo09.studyhub_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import ru.sdevo09.studyhub_backend.model.ScheduleEntry;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@AllArgsConstructor
@Getter
public class ScheduleEntryDto {
    private int id;
    private String subject;
    private LocalTime start;
    private LocalTime end;
    private String name;
    private String surname;
    private String middleName;
    private ScheduleEntry.LessonType lessonType;
    private String room;
    private Integer subgroup;
    private LocalDate date;
    @Setter
    private List<NotePreviewDto> notes;
}
