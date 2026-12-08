package ru.sdevo09.studyhub_backend.controller;

import java.time.LocalDate;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.controller.doc.ScheduleDoc;
import ru.sdevo09.studyhub_backend.dto.Calendar;
import ru.sdevo09.studyhub_backend.dto.ScheduleEntryDto;
import ru.sdevo09.studyhub_backend.dto.ScheduleEntryPreviewDto;
import ru.sdevo09.studyhub_backend.service.ScheduleService;

@RestController
@RequestMapping("/schedule")
@AllArgsConstructor
public class ScheduleController implements ScheduleDoc {
    private final ScheduleService service;

    @GetMapping("/weeks")
    public Calendar weeks(@AuthenticationPrincipal UserDetailsImpl user, @RequestParam(required = false) String query,
                          @RequestParam LocalDate from, @RequestParam LocalDate to) {
        return service.weeks(user, query, from, to);
    }

    @GetMapping
    public ResponseEntity<List<ScheduleEntryDto>> getEntries(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                                             @RequestParam LocalDate from,
                                                             @RequestParam LocalDate to) {
        return service.getEntries(userDetails.getId(), from, to)
                .map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @GetMapping("/previews")
    public ResponseEntity<List<ScheduleEntryPreviewDto>> getPreviews(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                                              @RequestParam LocalDate from,
                                                              @RequestParam LocalDate to) {
        return service.getPreviews(userDetails.getId(), from, to)
                .map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @GetMapping("/{groupId}")
    public ResponseEntity<List<ScheduleEntryDto>> getEntriesForGroup(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                                           @PathVariable int groupId,
                                                           @RequestParam LocalDate from,
                                                           @RequestParam LocalDate to) {
        return ResponseEntity.ok(service.getEntriesForGroup(groupId, from, to));
    }
}
