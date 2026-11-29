package ru.sdevo09.studyhub_backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.dto.NoteDto;
import ru.sdevo09.studyhub_backend.mapper.DtoMapper;
import ru.sdevo09.studyhub_backend.service.NoteService;

import java.util.List;

@AllArgsConstructor
@RestController("/notes")
public class NoteController {
    private NoteService noteService;
    private DtoMapper dtoMapper;
    @GetMapping
    ResponseEntity<List<NoteDto>> getAll(@AuthenticationPrincipal
    UserDetailsImpl userDetails) {
        return ResponseEntity.ok(noteService.getAll(userDetails.getId()).stream().map(dtoMapper::toDto).toList());
    }
}
