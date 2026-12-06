package ru.sdevo09.studyhub_backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.controller.doc.NoteDoc;
import ru.sdevo09.studyhub_backend.dto.NoteDto;
import ru.sdevo09.studyhub_backend.dto.NotePreviewDto;
import ru.sdevo09.studyhub_backend.dto.TopicDto;
import ru.sdevo09.studyhub_backend.mapper.DomainMapper;
import ru.sdevo09.studyhub_backend.mapper.DtoMapper;
import ru.sdevo09.studyhub_backend.service.NoteService;

import java.util.List;

@RestController
@AllArgsConstructor
public class NoteController implements NoteDoc {
    private NoteService noteService;
    private DtoMapper dtoMapper;
    private DomainMapper domainMapper;

    @GetMapping("/notes/previews")
    public ResponseEntity<List<NotePreviewDto>> getPreviews(@AuthenticationPrincipal
                                         UserDetailsImpl userDetails) {
        return ResponseEntity.ok(noteService.getAllPreviews(userDetails.getId()).stream().map(dtoMapper::toPreviewDto).toList());
    }
    @GetMapping("/topics/{topicId}/notes/previews")
    public ResponseEntity<List<NotePreviewDto>> getPreviewsByTopic(@AuthenticationPrincipal
                                                            UserDetailsImpl userDetails,
                                                            @PathVariable int topicId) {
        return ResponseEntity.ok(noteService.getAllPreviewsByTopic(userDetails.getId(), topicId)
                .stream().map(dtoMapper::toPreviewDto).toList());
    }
    @PostMapping("/topics")
    public Integer createTopic(@AuthenticationPrincipal UserDetailsImpl userDetails,
                               @RequestBody TopicDto topicDto) {
        return noteService.saveTopic(userDetails.getId(), domainMapper.toDomain(topicDto));
    }
    @GetMapping("/topics")
    public ResponseEntity<List<TopicDto>> getTopics(@AuthenticationPrincipal
                                             UserDetailsImpl userDetails) {
        return ResponseEntity.ok(noteService.getTopics(userDetails.getId()).stream().map(dtoMapper::toDto).toList());
    }
    @GetMapping("/notes/{id}")
    public ResponseEntity<NoteDto> getNote(@AuthenticationPrincipal
                                               UserDetailsImpl userDetails,
                                           @PathVariable int id) {
        var res = noteService.getNote(id).map(note -> dtoMapper.toDto(note, noteService.lessonContext(note.getLessonId())));
        return res.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }
    @PostMapping("/notes")
    public ResponseEntity<Integer> createNote(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                           @RequestBody NoteDto noteDto) {
        var res = noteService.saveNote(userDetails.getId(), userDetails.getRole(), domainMapper.toDomain(noteDto));
        return ResponseEntity.ok(res);
    }
    @PatchMapping("/notes/{id}")
    public ResponseEntity<Void> pinNote(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                           @PathVariable int id,
                                           @RequestParam Integer lessonId) {
        noteService.pinNote(id, lessonId);
        return ResponseEntity.ok().build();
    }
}
