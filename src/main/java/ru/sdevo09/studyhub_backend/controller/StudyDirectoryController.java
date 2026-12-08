package ru.sdevo09.studyhub_backend.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.dto.Change;
import ru.sdevo09.studyhub_backend.dto.GroupInfo;
import ru.sdevo09.studyhub_backend.dto.Member;
import ru.sdevo09.studyhub_backend.dto.Profile;
import ru.sdevo09.studyhub_backend.service.StudyDirectoryService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/directory")
public class StudyDirectoryController {
    private final StudyDirectoryService service;

    @GetMapping("/profile")
    public Profile profile(@AuthenticationPrincipal UserDetailsImpl user) {
        return service.profile(user);
    }

    @GetMapping("/members")
    public List<Member> members(@AuthenticationPrincipal UserDetailsImpl user) {
        return service.members(user);
    }

    @GetMapping("/groups")
    public List<String> searchGroups(@RequestParam String query) {
        return service.searchGroups(query);
    }

    @GetMapping("/group")
    public GroupInfo group(@AuthenticationPrincipal UserDetailsImpl user, @RequestParam(required = false) String query) {
        return service.group(user, query);
    }

    @GetMapping("/schedule-changes")
    public List<Change> changes(@AuthenticationPrincipal UserDetailsImpl user) {
        return service.changes(user);
    }
}
