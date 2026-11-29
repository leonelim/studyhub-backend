package ru.sdevo09.studyhub_backend.repository;

import lombok.AllArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import ru.sdevo09.studyhub_backend.dto.ScheduleEntryDto;
import ru.sdevo09.studyhub_backend.dto.ScheduleEntryPreviewDto;
import ru.sdevo09.studyhub_backend.model.ScheduleEntry;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
@AllArgsConstructor
public class ScheduleRepository {
    private JdbcClient jdbcClient;
    private NoteRepository noteRepository;
    private static final String SQL_ENTRIES_BETWEEN = """
            select se.id, group_id as groupId, subject_id as subjectId, teacher_id as teacherId,
                start_time as start, end_time as "end", type as lessonType, room, subgroup, date,
                u.name, u.surname, u.middle_name as middleName, s.name as subject
            from schedule_entries se
            join subjects s on se.subject_id = s.id
            join users u on u.id = se.teacher_id
            where group_id = ? and date between ? and ?
            """;
    private static final String SQL_ENTRIES_BETWEEN_PREVIEW = """
            select se.id, s.name as subject, start_time as start, end_time as "end", date
            from schedule_entries se
            join subjects s on se.subject_id = s.id
            where group_id = ? and date between ? and ?
            """;
    /*
    public List<ScheduleEntryDto> findEntriesBetween(int groupId, LocalDate from, LocalDate to) {
        var lessons = jdbcClient.sql(SQL_ENTRIES_BETWEEN).params(groupId, from, to).query(ScheduleEntryDto.class).list();
        for (var lesson: lessons) {
            lesson.setNotes(noteRepository.findPreviewByLessonId(lesson.getId()));
        }
        return lessons;
    }

     */
    public List<ScheduleEntryDto> findEntriesBetween(int groupId, LocalDate from, LocalDate to) {
        var lessons = jdbcClient.sql(SQL_ENTRIES_BETWEEN)
                .params(groupId, from, to)
                .query((rs, rowNum) -> {
                    var dto = new ScheduleEntryDto(
                            rs.getInt("id"),
                            rs.getString("subject"),
                            rs.getObject("start", LocalTime.class),
                            rs.getObject("end", LocalTime.class),
                            rs.getString("name"),
                            rs.getString("surname"),
                            rs.getString("middleName"),
                            ScheduleEntry.LessonType.valueOf(rs.getString("lessonType")),
                            rs.getString("room"),
                            rs.getObject("subgroup", Integer.class),
                            rs.getObject("date", LocalDate.class),
                            null
                    );
                    return dto;
                })
                .list();

        for (var lesson : lessons) {
            lesson.setNotes(noteRepository.findPreviewByLessonId(lesson.getId()));
        }
        return lessons;
    }
    public List<ScheduleEntryPreviewDto> findPreviewEntriesBetween(int groupId, LocalDate from, LocalDate to) {
        return jdbcClient.sql(SQL_ENTRIES_BETWEEN_PREVIEW).params(groupId, from, to).query(ScheduleEntryPreviewDto.class).list();
    }
}
