package ru.sdevo09.studyhub_backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.dto.NoteDto;
import ru.sdevo09.studyhub_backend.model.Note;
import ru.sdevo09.studyhub_backend.repository.NoteRepository;

import java.util.List;

@AllArgsConstructor
@RestController
public class StudentController {
    private NoteRepository noteRepository;
    @PostMapping("/notes")
    public ResponseEntity<Void> createNote(@AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestBody NoteDto noteDto) {
        noteRepository.saveNotes(userDetails.getId(), noteDto.content());
        return ResponseEntity.ok().build();
    }
    @GetMapping("/notes")
    public ResponseEntity<List<Note>> getNotes(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok().body(noteRepository.getNotesForUser(userDetails.getId()));
    }
}
