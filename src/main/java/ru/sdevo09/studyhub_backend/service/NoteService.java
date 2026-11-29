package ru.sdevo09.studyhub_backend.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import ru.sdevo09.studyhub_backend.model.Note;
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
    public Optional<Note> getNote(int id) {
        return noteRepository.findById(id);
    }
    public void saveNote(int userId, Note note) {
        noteRepository.saveNote(userId, note);
    }
    public void pinNote(int noteId, int lessonId) {
        noteRepository.pinNote(noteId, lessonId);
    }
}
