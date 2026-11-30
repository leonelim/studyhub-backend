package ru.sdevo09.studyhub_backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.dto.NoteDto;
import ru.sdevo09.studyhub_backend.dto.NotePreviewDto;
import ru.sdevo09.studyhub_backend.mapper.DomainMapper;
import ru.sdevo09.studyhub_backend.mapper.DtoMapper;
import ru.sdevo09.studyhub_backend.service.NoteService;

import java.util.List;

@RestController
@RequestMapping("/notes")
@AllArgsConstructor
public class NoteController {
    private NoteService noteService;
    private DtoMapper dtoMapper;
    private DomainMapper domainMapper;

    @GetMapping("/preview")
    ResponseEntity<List<NotePreviewDto>> getPreviews(@AuthenticationPrincipal
                                         UserDetailsImpl userDetails) {
        return ResponseEntity.ok(noteService.getAllPreviews(userDetails.getId()).stream().map(dtoMapper::toPreviewDto).toList());
    }
    @GetMapping("/{id}")
    ResponseEntity<NoteDto> getNote(@AuthenticationPrincipal
                                                     UserDetailsImpl userDetails,
                                                     @PathVariable int id) {
        var res = noteService.getNote(id).map(note -> dtoMapper.toDto(note));
        return res.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }
    @PostMapping
    public ResponseEntity<Void> createNote(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                           @RequestBody NoteDto noteDto) {
        noteService.saveNote(userDetails.getId(), domainMapper.toDomain(noteDto));
        return ResponseEntity.ok().build();
    }
    @PatchMapping("/{id}")
    public ResponseEntity<Void> pinNote(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                           @PathVariable int id,
                                           @RequestParam Integer lessonId) {
        noteService.pinNote(id, lessonId);
        return ResponseEntity.ok().build();
    }
}
