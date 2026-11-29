package ru.sdevo09.studyhub_backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.dto.NoteDto;
import ru.sdevo09.studyhub_backend.mapper.DtoMapper;
import ru.sdevo09.studyhub_backend.repository.NoteRepository;
import ru.sdevo09.studyhub_backend.service.NoteService;

import java.util.List;

@RestController
@RequestMapping("/notes")
@AllArgsConstructor
public class NoteController {
    private NoteService noteService;
    private NoteRepository noteRepository;
    private DtoMapper dtoMapper;
    @GetMapping
    ResponseEntity<List<NoteDto>> getAll(@AuthenticationPrincipal
    UserDetailsImpl userDetails) {
        return ResponseEntity.ok(noteService.getAll(userDetails.getId()).stream().map(dtoMapper::toDto).toList());
    }
    public ResponseEntity<Void> createNote(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                           @RequestBody NoteDto noteDto) {
        noteRepository.saveNotes(userDetails.getId(), noteDto.content());
        return ResponseEntity.ok().build();
    }
}
