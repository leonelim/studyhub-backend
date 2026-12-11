package ru.sdevo09.studyhub_backend.repository;

import lombok.AllArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import ru.sdevo09.studyhub_backend.model.Student;

@Repository
@AllArgsConstructor
public class StudentRepository {
    private JdbcClient jdbcClient;
    private static final String SQL_FIND_GROUP_ID = """
            select *
            from students
            where student_id = ?
            """;
    public int findGroupIdById(int id) {
        return jdbcClient.sql(SQL_FIND_GROUP_ID).params(id).query(Student.class).single().getGroupId();
    }
}
