package ru.sdevo09.studyhub_backend.service;

import java.util.List;
import java.util.Optional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import ru.sdevo09.studyhub_backend.dto.NoteDto;
import ru.sdevo09.studyhub_backend.mapper.DtoMapper;
import ru.sdevo09.studyhub_backend.model.Note;
import ru.sdevo09.studyhub_backend.model.Topic;
import ru.sdevo09.studyhub_backend.model.User;
import ru.sdevo09.studyhub_backend.repository.NoteRepository;

@AllArgsConstructor
@Service
public class NoteService {
    private NoteRepository noteRepository;
    private final DtoMapper dtoMapper;

    public Optional<NoteDto> findNoteDto(int id) {
        return getNote(id).map(note -> dtoMapper.toDto(note, lessonContext(note.getLessonId())));
    }
    public List<Note> getAllPreviews(int userId) {
        return noteRepository.findByUserId(userId);
    }
    public List<Note> getAllPreviewsByTopic(int userId, int topicId) {
        return noteRepository.findByUserIdAndTopicId(userId, topicId);
    }
    public NoteDto.LessonContext lessonContext(Integer id) {
        return id == null ? null : noteRepository.lessonContext(id);
    }

    public Optional<Note> getNote(int id) {
        return noteRepository.findById(id);
    }
    public int saveNote(int userId, User.Role role, Note note) {
        return noteRepository.saveNote(userId, role, note);
    }
    public void pinNote(int noteId, int lessonId) {
        noteRepository.pinNote(noteId, lessonId);
    }
    public List<Topic> getTopics(int userId) {
        return noteRepository.findTopics(userId);
    }
    public int saveTopic(int userId, Topic topic) {
        return noteRepository.saveTopic(userId, topic);
    }
}
