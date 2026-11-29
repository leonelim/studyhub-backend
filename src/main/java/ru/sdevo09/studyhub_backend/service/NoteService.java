package ru.sdevo09.studyhub_backend.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import ru.sdevo09.studyhub_backend.model.Note;
import ru.sdevo09.studyhub_backend.repository.NoteRepository;

import java.util.List;

@AllArgsConstructor
@Service
public class NoteService {
    private NoteRepository noteRepository;
    public List<Note> getAll(int id) {
        return noteRepository.getNotesForUser(id);
    }
}
