package ru.sdevo09.studyhub_backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.controller.doc.ScheduleDoc;
import ru.sdevo09.studyhub_backend.dto.ScheduleEntryDto;
import ru.sdevo09.studyhub_backend.dto.ScheduleEntryPreviewDto;
import ru.sdevo09.studyhub_backend.repository.ScheduleRepository;
import ru.sdevo09.studyhub_backend.repository.StudentRepository;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/schedule")
@AllArgsConstructor
public class ScheduleController implements ScheduleDoc {
    private ScheduleRepository scheduleRepository;
    private StudentRepository studentRepository;

    @GetMapping
    public ResponseEntity<List<ScheduleEntryDto>> getEntries(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                                             @RequestParam LocalDate from,
                                                             @RequestParam LocalDate to) {
        return studentRepository.findGroupIdById(userDetails.getId())
                .map(groupId -> ResponseEntity.ok(scheduleRepository.findEntriesBetween(userDetails.getId(), groupId, from, to)))
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }
    @GetMapping(params = "name")
    public ResponseEntity<List<ScheduleEntryDto>> getEntriesForGroupName(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                                                         @RequestParam String name,
                                                                         @RequestParam LocalDate from,
                                                                         @RequestParam LocalDate to) {
        return ResponseEntity.ok(scheduleRepository.findEntriesBetweenName(userDetails.getId(), name, from, to));
    }

    @GetMapping("/previews")
    public ResponseEntity<List<ScheduleEntryPreviewDto>> getPreviews(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                                              @RequestParam LocalDate from,
                                                              @RequestParam LocalDate to) {
        return studentRepository.findGroupIdById(userDetails.getId())
                .map(groupId -> ResponseEntity.ok(scheduleRepository.findPreviewEntriesBetween(groupId, from, to)))
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }
    @GetMapping("/{groupId}")
    public ResponseEntity<List<ScheduleEntryDto>> getEntriesForGroup(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                                           @PathVariable int groupId,
                                                           @RequestParam LocalDate from,
                                                           @RequestParam LocalDate to) {
        return ResponseEntity.ok(scheduleRepository.findEntriesBetween(userDetails.getId(), groupId, from, to));
    }
}
