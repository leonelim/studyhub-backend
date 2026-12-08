package ru.sdevo09.studyhub_backend.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.dto.Channel;
import ru.sdevo09.studyhub_backend.dto.Pin;
import ru.sdevo09.studyhub_backend.dto.Update;
import ru.sdevo09.studyhub_backend.service.ListPreferencesService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/preferences")
public class ListPreferencesController {
    private final ListPreferencesService service;

    @GetMapping("/channels")
    public List<Channel> channels(@AuthenticationPrincipal UserDetailsImpl user) {
        return service.channels(user);
    }

    @PutMapping("/channels")
    public void update(@AuthenticationPrincipal UserDetailsImpl user, @RequestBody Update change) {
        service.update(user, change);
    }

    @GetMapping("/notes")
    public List<Integer> pins(@AuthenticationPrincipal UserDetailsImpl user, @RequestParam(required = false) Integer scope) {
        return service.pins(user, scope);
    }

    @PutMapping("/notes/{id}")
    public void pin(@AuthenticationPrincipal UserDetailsImpl user, @PathVariable int id, @RequestBody Pin pin) {
        service.pin(user, id, pin);
    }
}
