package ru.sdevo09.studyhub_backend.repository;

import lombok.AllArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Repository;
import ru.sdevo09.studyhub_backend.model.Note;

import java.util.List;
import java.util.Optional;

@AllArgsConstructor
@Repository
public class NoteRepository {
    private final JdbcClient jdbcClient;
    private final PasswordEncoder passwordEncoder;
    private static final String SQL_SAVE_NOTE= """
            insert into notes
            values
            (default, ?, ?, ?, ?, ?::note_priority, ?)
            """;
    private static final String SQL_FIND_BY_USER_ID= """
            select title, left(content, 20) as content,
                emoji, priority, lesson_id as lessonId
            from notes
            where user_id = ?
            """;
    private static final String SQL_FIND_BY_ID = """
            select id, user_id as "userId", title, content,
                emoji, priority, lesson_id as lessonId
            from notes
            where id = ?
            """;
    public List<Note> findByUserId(int userId) {
        return jdbcClient.sql(SQL_FIND_BY_USER_ID).param(userId).query(Note.class).list();
    }
    public Optional<Note> findById(int id) {
        return jdbcClient.sql(SQL_FIND_BY_ID).param(id).query(Note.class).optional();
    }
    public void saveNote(int userId, Note note) {
        jdbcClient.sql(SQL_SAVE_NOTE).params(userId, note.getTitle(), note.getContent(),
                note.getEmoji(), note.getPriority().toString(), note.getLessonId()).update();
    }
}
