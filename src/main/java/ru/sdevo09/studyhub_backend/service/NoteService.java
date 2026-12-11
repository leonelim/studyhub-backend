package ru.sdevo09.studyhub_backend.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import ru.sdevo09.studyhub_backend.dto.NoteBlockDto;
import ru.sdevo09.studyhub_backend.model.Note;
import ru.sdevo09.studyhub_backend.model.Topic;
import ru.sdevo09.studyhub_backend.repository.NoteRepository;

import java.util.List;
import java.util.Optional;

@AllArgsConstructor
@Service
public class NoteService {
    private NoteRepository noteRepository;
    public List<Note> getAllPreviews(int userId) {
        return noteRepository.findByUserId(userId);
    }
    public List<Note> getAllPreviewsByTopic(int userId, int topicId) {
        return noteRepository.findByUserIdAndTopicId(userId, topicId);
    }
    public Optional<Note> getNote(int userId, int id) {
        return noteRepository.findById(userId, id);
    }
    public int saveNote(int userId, Note note) {
        return noteRepository.saveNote(userId, note);
    }
    public boolean setLesson(int userId, int noteId, Integer lessonId) {
        return noteRepository.setLesson(userId, noteId, lessonId);
    }
    public List<Topic> getTopics(int userId) {
        return noteRepository.findTopics(userId);
    }
    public int saveTopic(int userId, Topic topic) {
        return noteRepository.saveTopic(userId, topic);
    }

    public boolean setTopic(int userId, int noteId, Integer topicId) {
        return noteRepository.setTopic(userId, noteId, topicId);
    }

    public boolean setPinned(int userId, int noteId, boolean pinned) {
        return noteRepository.setPinned(userId, noteId, pinned);
    }

    public boolean setTopicPinned(int userId, int noteId, int topicId, boolean pinned) {
        return noteRepository.setTopicPinned(userId, noteId, topicId, pinned);
    }

    public List<NoteBlockDto> getBlocks(int userId, int noteId) {
        return noteRepository.findBlocks(userId, noteId);
    }

    public Optional<Integer> createBlock(int userId, int noteId, NoteBlockDto block) {
        return noteRepository.createBlock(userId, noteId, block);
    }

    public boolean deleteBlock(int userId, int noteId, int blockId) {
        return noteRepository.deleteBlock(userId, noteId, blockId);
    }

    public boolean deleteNote(int userId, int noteId) {
        return noteRepository.deleteNote(userId, noteId);
    }

    public boolean deleteTopic(int userId, int topicId) {
        return noteRepository.deleteTopic(userId, topicId);
    }
}
