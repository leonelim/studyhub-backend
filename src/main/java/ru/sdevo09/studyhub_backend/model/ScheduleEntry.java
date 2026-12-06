package ru.sdevo09.studyhub_backend.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ScheduleEntry {
    private int id;
    private int groupId;
    private int subjectId;
    //private TimeSlot timeslot;
    private LocalTime start;
    private LocalTime end;
    private int teacherId;
    private LessonType lessonType;
    private String room;
    private Integer subgroup;
    private LocalDate date;
    private Presence presence;
    public enum LessonType {
        LESSON, PRACTICE, LABORATORY, EXAM, CONFERENCE
    }
    public enum Presence {
        NEED_TO_CHECK,
        NO_NEED_TO_CHECK,
        CHECKED
    }
    public record TimeSlot(LocalTime start, LocalTime end) {}
}
