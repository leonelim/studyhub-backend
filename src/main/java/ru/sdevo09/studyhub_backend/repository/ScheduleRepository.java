package ru.sdevo09.studyhub_backend.repository;

import lombok.AllArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import ru.sdevo09.studyhub_backend.dto.CreateScheduleEntryDto;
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
    public int createEntry(CreateScheduleEntryDto entry) {
        return jdbcClient.sql("call create_schedule_entry(?, ?, ?, ?, ?, ?, ?, ?, ?, null)")
                .params(entry.groupId(), entry.subjectId(), entry.teacherId(), entry.start(), entry.end(),
                        entry.lessonType().name(), entry.room(), entry.subgroup(), entry.date())
                .query(Integer.class).single();
    }

    public List<ScheduleEntryDto> findEntriesBetween(int userId, int groupId, LocalDate from, LocalDate to) {
        var lessons = jdbcClient.sql("select * from schedule_between(?, ?, ?)")
                .params(groupId, from, to)
                .query((rs, rowNum) -> {
                    var dto = new ScheduleEntryDto(
                            rs.getInt("id"),
                            rs.getString("subject"),
                            rs.getObject("start", LocalTime.class),
                            rs.getObject("end", LocalTime.class),
                            rs.getString("name"),
                            rs.getString("surname"),
                            rs.getString("middle_name"),
                            ScheduleEntry.LessonType.valueOf(rs.getString("lesson_type")),
                            rs.getString("room"),
                            rs.getObject("subgroup", Integer.class),
                            rs.getObject("date", LocalDate.class),
                            null
                    );
                    return dto;
                })
                .list();

        for (var lesson : lessons) {
            lesson.setNotes(noteRepository.findPreviewByLessonId(userId, lesson.getId()));
        }
        return lessons;
    }
    public List<ScheduleEntryDto> findEntriesBetweenName(int userId, String name, LocalDate from, LocalDate to) {
        var lessons = jdbcClient.sql("select * from schedule_between_name(?, ?, ?)")
                .params(name, from, to)
                .query((rs, rowNum) -> {
                    var dto = new ScheduleEntryDto(
                            rs.getInt("id"),
                            rs.getString("subject"),
                            rs.getObject("start", LocalTime.class),
                            rs.getObject("end", LocalTime.class),
                            rs.getString("name"),
                            rs.getString("surname"),
                            rs.getString("middle_name"),
                            ScheduleEntry.LessonType.valueOf(rs.getString("lesson_type")),
                            rs.getString("room"),
                            rs.getObject("subgroup", Integer.class),
                            rs.getObject("date", LocalDate.class),
                            null
                    );
                    return dto;
                })
                .list();

        for (var lesson : lessons) {
            lesson.setNotes(noteRepository.findPreviewByLessonId(userId, lesson.getId()));
        }
        return lessons;
    }
    public List<ScheduleEntryPreviewDto> findPreviewEntriesBetween(int groupId, LocalDate from, LocalDate to) {
        return jdbcClient.sql("select * from schedule_between(?, ?, ?)").params(groupId, from, to)
                .query(ScheduleEntryPreviewDto.class).list();
    }
}
