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
    private static final String SQL_ENTRIES_FOR_TODAY = """
            select *
            from schedule_entries
            where group_id = ? and date = ?
            """;
    public List<ScheduleEntry> getEntries(int groupId, LocalDate date) {
        return jdbcClient.sql(SQL_ENTRIES_FOR_TODAY).params(groupId, date).query(ScheduleEntry.class).list();
    }
}
