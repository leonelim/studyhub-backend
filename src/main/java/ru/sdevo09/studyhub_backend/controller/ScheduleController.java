package ru.sdevo09.studyhub_backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.controller.doc.ScheduleDoc;
import ru.sdevo09.studyhub_backend.dto.ScheduleEntryDto;
import ru.sdevo09.studyhub_backend.dto.ScheduleEntryPreviewDto;
import ru.sdevo09.studyhub_backend.mapper.ScheduleMapper;
import ru.sdevo09.studyhub_backend.model.ScheduleEntry;
import ru.sdevo09.studyhub_backend.model.User;
import ru.sdevo09.studyhub_backend.repository.ScheduleRepository;
import ru.sdevo09.studyhub_backend.repository.StudentRepository;
import ru.sdevo09.studyhub_backend.repository.UserRepository;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/schedule")
@AllArgsConstructor
public class ScheduleController implements ScheduleDoc {
    private ScheduleRepository scheduleRepository;
    private UserRepository userRepository;
    private StudentRepository studentRepository;

    @GetMapping
    public ResponseEntity<List<ScheduleEntryDto>> getEntries(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                                             @RequestParam LocalDate from,
                                                             @RequestParam LocalDate to) {
        User user = userRepository.findById(userDetails.getId()).get();
        if (user.getRole() == User.Role.STUDENT || user.getRole() == User.Role.STUDENT_LEADER) {
            int groupId = studentRepository.findGroupIdById(user.getId());
            return ResponseEntity.ok(scheduleRepository.findEntriesBetween(groupId, from, to));
        }
        return ResponseEntity.badRequest().build();
    }
    @GetMapping("/previews")
    public ResponseEntity<List<ScheduleEntryPreviewDto>> getPreviews(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                                              @RequestParam LocalDate from,
                                                              @RequestParam LocalDate to) {
        User user = userRepository.findById(userDetails.getId()).get();
        if (user.getRole() == User.Role.STUDENT || user.getRole() == User.Role.STUDENT_LEADER) {
            int groupId = studentRepository.findGroupIdById(user.getId());
            var res = scheduleRepository.findPreviewEntriesBetween(groupId, from, to);
            return ResponseEntity.ok(res);

        }
        return ResponseEntity.badRequest().build();
    }
    @GetMapping("/{groupId}")
    public ResponseEntity<List<ScheduleEntryDto>> getEntriesForGroup(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                                           @PathVariable int groupId,
                                                           @RequestParam LocalDate from,
                                                           @RequestParam LocalDate to) {
        return ResponseEntity.ok(scheduleRepository.findEntriesBetween(groupId, from, to));
    }
}
