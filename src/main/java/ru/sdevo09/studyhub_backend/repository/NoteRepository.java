package ru.sdevo09.studyhub_backend.repository;

import lombok.AllArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import ru.sdevo09.studyhub_backend.dto.NoteBlockDto;
import ru.sdevo09.studyhub_backend.dto.NotePreviewDto;
import ru.sdevo09.studyhub_backend.model.Note;
import ru.sdevo09.studyhub_backend.model.Topic;

import java.util.List;
import java.util.Optional;

@AllArgsConstructor
@Repository
public class NoteRepository {
    private final JdbcClient jdbcClient;

    public List<Topic> findTopics(int userId) {
        return jdbcClient.sql("select * from note_topics_for_user(?)").param(userId).query(Topic.class).list();
    }

    public List<Note> findByUserId(int userId) {
        return jdbcClient.sql("select * from note_previews(?)").param(userId).query(Note.class).list();
    }

    public List<Note> findByUserIdAndTopicId(int userId, int topicId) {
        return jdbcClient.sql("select * from note_previews(?, ?)").params(userId, topicId).query(Note.class).list();
    }

    public Optional<Note> findById(int userId, int id) {
        return jdbcClient.sql("select * from find_note(?, ?)").params(userId, id).query(Note.class).optional();
    }

    public List<NotePreviewDto> findPreviewByLessonId(int userId, int lessonId) {
        return jdbcClient.sql("select * from note_previews(?, null, ?)").params(userId, lessonId)
                .query(NotePreviewDto.class).list();
    }

    public int saveNote(int userId, Note note) {
        return jdbcClient.sql("select create_note(?, ?, ?, ?, ?)")
                .params(userId, note.getTitle(), note.getText(), note.getEmoji(), note.getLessonId())
                .query(Integer.class).single();
    }

    public int saveTopic(int userId, Topic topic) {
        return jdbcClient.sql("select create_note_topic(?, ?)").params(userId, topic.getTitle()).query(Integer.class).single();
    }

    public boolean setLesson(int userId, int noteId, Integer lessonId) {
        return jdbcClient.sql("select set_note_lesson(?, ?, ?)").params(userId, noteId, lessonId)
                .query(Boolean.class).single();
    }

    public boolean setTopic(int userId, int noteId, Integer topicId) {
        return jdbcClient.sql("select set_note_topic(?, ?, ?)").params(userId, noteId, topicId)
                .query(Boolean.class).single();
    }

    public boolean setPinned(int userId, int noteId, boolean pinned) {
        return jdbcClient.sql("select set_note_pinned(?, ?, ?)").params(userId, noteId, pinned)
                .query(Boolean.class).single();
    }

    public boolean setTopicPinned(int userId, int noteId, int topicId, boolean pinned) {
        return jdbcClient.sql("select set_note_topic_pinned(?, ?, ?, ?)").params(userId, noteId, topicId, pinned)
                .query(Boolean.class).single();
    }

    public Optional<Integer> createBlock(int userId, int noteId, NoteBlockDto block) {
        return jdbcClient.sql("select create_note_block(?, ?, ?, ?, ?, ?)")
                .params(userId, noteId, block.position(), block.title(), block.text(), block.emoji())
                .query(Integer.class).optional();
    }

    public List<NoteBlockDto> findBlocks(int userId, int noteId) {
        return jdbcClient.sql("select * from note_blocks_for_user(?, ?)").params(userId, noteId)
                .query(NoteBlockDto.class).list();
    }

    public boolean deleteBlock(int userId, int noteId, int blockId) {
        return jdbcClient.sql("select delete_note_block(?, ?, ?)").params(userId, noteId, blockId)
                .query(Boolean.class).single();
    }

    public boolean deleteNote(int userId, int noteId) {
        return jdbcClient.sql("select delete_note(?, ?)").params(userId, noteId).query(Boolean.class).single();
    }

    public boolean deleteTopic(int userId, int topicId) {
        return jdbcClient.sql("select delete_note_topic(?, ?)").params(userId, topicId).query(Boolean.class).single();
    }
}
