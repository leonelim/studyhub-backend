package ru.sdevo09.studyhub_backend.repository;

import lombok.AllArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Repository;
import ru.sdevo09.studyhub_backend.model.Note;

import java.util.List;

@AllArgsConstructor
@Repository
public class NoteRepository {
    private final JdbcClient jdbcClient;
    private final PasswordEncoder passwordEncoder;
    private static final String SAVE_NOTE = """
            insert into notes
            values
            (default, ?, ?)
            """;
    private static final String GET_NOTES_BY_USER_ID = """
            select id, user_id as "userId", content
            from notes
            where user_id = ?
            """;
    public List<Note> getNotesForUser(int userId) {
        return jdbcClient.sql(GET_NOTES_BY_USER_ID).param(userId).query(Note.class).list();
    }
    public void saveNotes(int userId, String content) {
        jdbcClient.sql(SAVE_NOTE).params(userId, content).update();
    }
}
