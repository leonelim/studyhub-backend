package ru.sdevo09.studyhub_backend.repository;

import lombok.AllArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@AllArgsConstructor
public class StudentRepository {
    private JdbcClient jdbcClient;

    public Optional<Integer> findGroupIdById(int id) {
        return jdbcClient.sql("select student_group(?)").param(id).query(Integer.class).optional();
    }
}
