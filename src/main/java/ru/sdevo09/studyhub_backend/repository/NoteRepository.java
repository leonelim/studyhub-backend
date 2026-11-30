package ru.sdevo09.studyhub_backend.repository;

import lombok.AllArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Repository;
import ru.sdevo09.studyhub_backend.dto.NotePreviewDto;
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
            (default, ?, ?, ?, ?, ?::user_role, ?)
            """;
    private static final String SQL_FIND_BY_USER_ID= """
            select title, left(content, 20) as content,
                emoji, owner_role as ownerRole, lesson_id as lessonId
            from notes
            where user_id = ?
            """;
    private static final String SQL_FIND_BY_ID = """
            select id, user_id as "userId", title, content,
                emoji, owner_role as ownerRole, lesson_id as lessonId
            from notes
            where id = ?
            """;
    private static final String SQL_FIND_BY_LESSON_ID = """
            select title, left(content, 20) as preview,
                emoji, owner_role as ownerRole, lesson_id as lessonId
            from notes
            where lesson_id = ?
            """;
    private static final String SQL_PIN_NOTE = """
            update notes
            set lesson_id = ?
            where id = ?
            """;
    public List<Note> findByUserId(int userId) {
        return jdbcClient.sql(SQL_FIND_BY_USER_ID).param(userId).query(Note.class).list();
    }
    public Optional<Note> findById(int id) {
        return jdbcClient.sql(SQL_FIND_BY_ID).param(id).query(Note.class).optional();
    }
    public List<NotePreviewDto> findPreviewByLessonId(int lessonId) {
        return jdbcClient.sql(SQL_FIND_BY_LESSON_ID).param(lessonId).query(NotePreviewDto.class).list();
    }
    public void saveNote(int userId, Note note) {
        jdbcClient.sql(SQL_SAVE_NOTE).params(userId, note.getTitle(), note.getContent(),
                note.getEmoji(), note.getOwnerRole().toString(), note.getLessonId()).update();
    }
    public void pinNote(int noteId, int lessonId) {
        jdbcClient.sql(SQL_PIN_NOTE).params(lessonId, noteId).update();
    }
}
