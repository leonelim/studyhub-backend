package ru.sdevo09.studyhub_backend.controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.controller.doc.NoteDoc;
import ru.sdevo09.studyhub_backend.dto.NoteBlockDto;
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
                               @Valid @RequestBody TopicDto topicDto) {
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
        var res = noteService.getNote(userDetails.getId(), id).map(dtoMapper::toDto);
        return res.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }
    @PostMapping("/notes")
    public ResponseEntity<Integer> createNote(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                           @Valid @RequestBody NoteDto noteDto) {
        var res = noteService.saveNote(userDetails.getId(), domainMapper.toDomain(noteDto));
        return ResponseEntity.ok(res);
    }
    @PatchMapping("/notes/{id}")
    public ResponseEntity<Void> pinNote(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                           @PathVariable int id,
                                           @RequestParam Integer lessonId) {
        requireChanged(noteService.setLesson(userDetails.getId(), id, lessonId));
        return ResponseEntity.ok().build();
    }

    @PutMapping("/notes/{id}/topic")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void setTopic(@AuthenticationPrincipal UserDetailsImpl userDetails, @PathVariable int id,
                         @RequestParam(required = false) Integer topicId) {
        requireChanged(noteService.setTopic(userDetails.getId(), id, topicId));
    }

    @PatchMapping("/notes/{id}/pinned")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void setPinned(@AuthenticationPrincipal UserDetailsImpl userDetails, @PathVariable int id,
                          @RequestParam boolean pinned) {
        requireChanged(noteService.setPinned(userDetails.getId(), id, pinned));
    }

    @PatchMapping("/topics/{topicId}/notes/{id}/pinned")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void setTopicPinned(@AuthenticationPrincipal UserDetailsImpl userDetails,
                               @PathVariable int topicId, @PathVariable int id, @RequestParam boolean pinned) {
        requireChanged(noteService.setTopicPinned(userDetails.getId(), id, topicId, pinned));
    }

    @GetMapping("/notes/{id}/blocks")
    public List<NoteBlockDto> getBlocks(@AuthenticationPrincipal UserDetailsImpl userDetails, @PathVariable int id) {
        return noteService.getBlocks(userDetails.getId(), id);
    }

    @PostMapping("/notes/{id}/blocks")
    @ResponseStatus(HttpStatus.CREATED)
    public int createBlock(@AuthenticationPrincipal UserDetailsImpl userDetails, @PathVariable int id,
                           @Valid @RequestBody NoteBlockDto block) {
        return noteService.createBlock(userDetails.getId(), id, block)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/notes/{id}/blocks/{blockId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBlock(@AuthenticationPrincipal UserDetailsImpl userDetails, @PathVariable int id,
                            @PathVariable int blockId) {
        requireChanged(noteService.deleteBlock(userDetails.getId(), id, blockId));
    }

    @DeleteMapping("/notes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteNote(@AuthenticationPrincipal UserDetailsImpl userDetails, @PathVariable int id) {
        requireChanged(noteService.deleteNote(userDetails.getId(), id));
    }

    @DeleteMapping("/topics/{topicId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTopic(@AuthenticationPrincipal UserDetailsImpl userDetails, @PathVariable int topicId) {
        requireChanged(noteService.deleteTopic(userDetails.getId(), topicId));
    }

    private void requireChanged(boolean changed) {
        if (!changed) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }
}
