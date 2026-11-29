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
    private static final String SQL_SAVE_NOTE= """
            insert into notes
            values
            (default, ?, ?, ?, ?)
            """;
    private static final String SQL_FIND_BY_USER_ID= """
            select id, user_id as "userId", left(content, 20)
            from notes
            where user_id = ?
            """;
    public List<Note> findNotesByUserId(int userId) {
        return jdbcClient.sql(SQL_FIND_BY_USER_ID).param(userId).query(Note.class).list();
    }
    public void saveNote(Note note) {
        jdbcClient.sql(SQL_SAVE_NOTE).params(note.getUserId(), note.getContent(),
                note.getEmoji(), note.getPriority()).update();
    }
}
