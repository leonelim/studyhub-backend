package ru.sdevo09.studyhub_backend.repository;

import lombok.AllArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import ru.sdevo09.studyhub_backend.model.ScheduleEntry;

import java.time.LocalDate;
import java.util.List;

@Repository
@AllArgsConstructor
public class ScheduleRepository {
    private JdbcClient jdbcClient;
    private static final String SQL_ENTRIES_FOR_ONE_DAY = """
            select *
            from schedule_entries
            where group_id = ? and date = ?
            """;
    private static final String SQL_ENTRIES_FOR_ONE_WEEK = """
            select *
            from schedule_entries
            where group_id = ? and date between :date and :date::date + '1 week'::interval
            """;
    private static final String SQL_ENTRIES_BETWEEN = """
            select *
            from schedule_entries
            where group_id = ? and date between ? and ?
            """;
    public List<ScheduleEntry> findEntriesForOneDay(int groupId, LocalDate date) {
        return jdbcClient.sql(SQL_ENTRIES_FOR_ONE_DAY).params(groupId, date).query(ScheduleEntry.class).list();
    }
    public List<ScheduleEntry> findEntriesForOneWeek(int groupId, LocalDate date) {
        return jdbcClient.sql(SQL_ENTRIES_FOR_ONE_WEEK).params(groupId, date).query(ScheduleEntry.class).list();
    }
    public List<ScheduleEntry> findEntriesBetween(int groupId, LocalDate from, LocalDate to) {
        return jdbcClient.sql(SQL_ENTRIES_FOR_ONE_WEEK).params(groupId, from, to).query(ScheduleEntry.class).list();
    }
}
