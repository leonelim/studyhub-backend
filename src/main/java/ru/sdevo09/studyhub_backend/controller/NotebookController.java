package ru.sdevo09.studyhub_backend.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.dto.Block;
import ru.sdevo09.studyhub_backend.dto.Entry;
import ru.sdevo09.studyhub_backend.dto.TopicAssignment;
import ru.sdevo09.studyhub_backend.dto.TopicName;
import ru.sdevo09.studyhub_backend.service.NotebookService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/notebook")
public class NotebookController {
    private final NotebookService service;

    @PostMapping("/notes")
    public int create(@AuthenticationPrincipal UserDetailsImpl user, @RequestBody Entry entry) {
        return service.create(user, entry);
    }

    @PutMapping("/notes/{id}")
    public void update(@AuthenticationPrincipal UserDetailsImpl user, @PathVariable int id, @RequestBody Entry entry) {
        service.update(user, id, entry);
    }

    @PutMapping("/notes/{id}/lesson")
    public void linkLesson(@AuthenticationPrincipal UserDetailsImpl user, @PathVariable int id,
                           @RequestParam(required = false) Integer lessonId) {
        service.linkLesson(user, id, lessonId);
    }

    @DeleteMapping("/notes/{id}")
    public void delete(@AuthenticationPrincipal UserDetailsImpl user, @PathVariable int id) {
        service.delete(user, id);
    }

    @GetMapping("/notes/{id}/blocks")
    public List<Block> blocks(@AuthenticationPrincipal UserDetailsImpl user, @PathVariable int id) {
        return service.blocks(user, id);
    }

    @PutMapping("/topics/{id}")
    public void rename(@AuthenticationPrincipal UserDetailsImpl user, @PathVariable int id, @RequestBody TopicName topic) {
        service.rename(user, id, topic);
    }

    @DeleteMapping("/topics/{id}")
    public void deleteTopic(@AuthenticationPrincipal UserDetailsImpl user, @PathVariable int id) {
        service.deleteTopic(user, id);
    }

    @PutMapping("/assign-topic")
    public void assign(@AuthenticationPrincipal UserDetailsImpl user, @RequestBody TopicAssignment assignment) {
        service.assign(user, assignment);
    }
}
