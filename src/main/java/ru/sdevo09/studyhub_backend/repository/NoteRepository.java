package ru.sdevo09.studyhub_backend.repository;

import lombok.AllArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Repository;
import ru.sdevo09.studyhub_backend.dto.NotePreviewDto;
import ru.sdevo09.studyhub_backend.model.Note;
import ru.sdevo09.studyhub_backend.model.Topic;
import ru.sdevo09.studyhub_backend.model.User;

import java.util.List;
import java.util.Optional;
import ru.sdevo09.studyhub_backend.dto.NoteDto;

@AllArgsConstructor
@Repository
public class NoteRepository {
    private final JdbcClient jdbcClient;
    private final PasswordEncoder passwordEncoder;
    private static final String SQL_SAVE_NOTE= """
            insert into notes
            values
            (default, ?, ?, ?, ?, ?::user_role, ?, ?)
            """;
    private static final String SQL_FIND_BY_USER_ID= """
            select id, title, left(content, 20) as content,
                emoji, owner_role as ownerRole, lesson_id, topic_id, (extract(epoch from updated_at) * 1000)::bigint as updated_at
            from notes
            where user_id = ?
            """;
    private static final String SQL_FIND_BY_USER_ID_AND_TOPIC_ID = """
            select id, title, left(content, 20) as content,
                emoji, owner_role as ownerRole, lesson_id, topic_id, (extract(epoch from updated_at) * 1000)::bigint as updated_at
            from notes
            where user_id = ? and topic_id = ?
            """;
    private static final String SQL_FIND_BY_ID = """
            select id, user_id as "userId", title, content,
                emoji, owner_role as ownerRole, lesson_id, topic_id, (extract(epoch from updated_at) * 1000)::bigint as updated_at
            from notes
            where id = ?
            """;
    private static final String SQL_FIND_BY_LESSON_ID = """
            select id, title, left(content, 20) as preview,
                emoji, owner_role as ownerRole, lesson_id, topic_id, (extract(epoch from updated_at) * 1000)::bigint as updated_at
            from notes
            where lesson_id = ?
            """;
    private static final String SQL_PIN_NOTE = """
            update notes
            set lesson_id = ?
            where id = ?
            """;
    private static final String SQL_FIND_TOPICS = """
            select *
            from note_topics
            where user_id = ?
            """;
    private static final String SQL_SAVE_TOPIC = """
            insert into note_topics
            values
            (default, ?, ?)
            """;
    public List<Topic> findTopics(int userId) {
        return jdbcClient.sql(SQL_FIND_TOPICS).params(userId).query(Topic.class).list();
    }
    public List<Note> findByUserId(int userId) {
        return jdbcClient.sql(SQL_FIND_BY_USER_ID).param(userId).query(Note.class).list();
    }
    public List<Note> findByUserIdAndTopicId(int userId, int topicId) {
        return jdbcClient.sql(SQL_FIND_BY_USER_ID_AND_TOPIC_ID).params(userId, topicId).query(Note.class).list();
    }
    public NoteDto.LessonContext lessonContext(int id) {
        return jdbcClient.sql("""
                select s.name as title, cast(e.date as text) as date, e.room
                from schedule_entries e join subjects s on s.id = e.subject_id where e.id = ?
                """).param(id).query(NoteDto.LessonContext.class).optional().orElse(null);
    }

    public Optional<Note> findById(int id) {
        return jdbcClient.sql(SQL_FIND_BY_ID).param(id).query(Note.class).optional();
    }
    public List<NotePreviewDto> findPreviewByLessonId(int lessonId) {
        return jdbcClient.sql(SQL_FIND_BY_LESSON_ID).param(lessonId).query(NotePreviewDto.class).list();
    }
    public int saveNote(int userId, User.Role role, Note note) {
        KeyHolder holder = new GeneratedKeyHolder();
        jdbcClient.sql(SQL_SAVE_NOTE).params(userId, note.getTitle(), note.getContent(),
                note.getEmoji(), role.toString(), note.getLessonId(), note.getTopicId()).update(holder, "id");
        return holder.getKey().intValue();
    }
    public int saveTopic(int userId, Topic topic) {
        KeyHolder holder = new GeneratedKeyHolder();
        jdbcClient.sql(SQL_SAVE_TOPIC).params(userId, topic.getTitle()).update(holder, "id");
        return holder.getKey().intValue();
    }
    public void pinNote(int noteId, int lessonId) {
        jdbcClient.sql(SQL_PIN_NOTE).params(lessonId, noteId).update();
    }
}
