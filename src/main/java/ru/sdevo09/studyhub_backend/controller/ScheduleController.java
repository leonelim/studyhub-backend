package ru.sdevo09.studyhub_backend.controller;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.model.ScheduleEntry;
import ru.sdevo09.studyhub_backend.model.User;
import ru.sdevo09.studyhub_backend.repository.ScheduleRepository;
import ru.sdevo09.studyhub_backend.repository.StudentRepository;
import ru.sdevo09.studyhub_backend.repository.UserRepository;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/schedule")
@AllArgsConstructor
public class ScheduleController {
    private ScheduleRepository scheduleRepository;
    private UserRepository userRepository;
    private StudentRepository studentRepository;
    @GetMapping
    ResponseEntity<List<ScheduleEntry>> getEntries(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        User user = userRepository.findById(userDetails.getId()).get();
        log.debug("user id {}", user.getId());
        if (user.getRole() == User.Role.STUDENT) {
            int groupId = studentRepository.findGroupIdById(user.getId());
            log.debug("schedule for group id: {}", groupId);
            log.debug("time: {}", LocalDate.now());
            return ResponseEntity.ok(scheduleRepository.getEntries(groupId, LocalDate.now()));
        }
        return ResponseEntity.badRequest().build();
    }
}
