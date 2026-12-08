package ru.sdevo09.studyhub_backend.controller;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.dto.Assignment;
import ru.sdevo09.studyhub_backend.dto.Membership;
import ru.sdevo09.studyhub_backend.dto.Topic;
import ru.sdevo09.studyhub_backend.service.ChatTopicService;

@RestController
@RequestMapping("/chat-topics")
@RequiredArgsConstructor
public class ChatTopicController {
    private final ChatTopicService service;

    @GetMapping
    public List<Topic> list(@AuthenticationPrincipal UserDetailsImpl user) {
        return service.list(user);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void save(@AuthenticationPrincipal UserDetailsImpl user, @PathVariable UUID id, @RequestBody Topic topic) {
        service.save(user, id, topic);
    }

    @GetMapping("/memberships")
    public List<Membership> memberships(@AuthenticationPrincipal UserDetailsImpl user) {
        return service.memberships(user);
    }

    @PutMapping("/memberships")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void assign(@AuthenticationPrincipal UserDetailsImpl user, @RequestBody Assignment assignment) {
        service.assign(user, assignment);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal UserDetailsImpl user, @PathVariable UUID id) {
        service.delete(user, id);
    }
}
