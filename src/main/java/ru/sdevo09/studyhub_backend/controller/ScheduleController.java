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

    private org.springframework.jdbc.core.simple.JdbcClient jdbc;

    public record Day(LocalDate date, List<ScheduleEntryDto> lessons) {}
    public record Week(int number, List<Day> days) {}
    public record Calendar(int groupId, String groupName, List<Week> weeks) {}

    @GetMapping("/weeks")
    public Calendar weeks(@AuthenticationPrincipal UserDetailsImpl user, @RequestParam(required=false) String query,
                          @RequestParam LocalDate from, @RequestParam LocalDate to) {
        var group = (query == null
                ? jdbc.sql("select g.id,g.name from groups g join students s on s.group_id=g.id where s.id=?").param(user.getId())
                : jdbc.sql("select id,name from groups where lower(name)=lower(?) or id::text=? order by id limit 1").params(query.trim(),query.trim()))
                .query(StudyDirectoryController.GroupInfo.class).optional()
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
        if (to.isBefore(from) || to.isAfter(from.plusYears(1))) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST);
        }
        var lessons = scheduleRepository.findEntriesBetween(group.id(), from, to).stream()
                .sorted(java.util.Comparator.comparing(ScheduleEntryDto::getStart).thenComparingInt(ScheduleEntryDto::getId))
                .collect(java.util.stream.Collectors.groupingBy(ScheduleEntryDto::getDate));
        var weeks = new java.util.LinkedHashMap<LocalDate,List<Day>>();
        from.datesUntil(to.plusDays(1)).forEach(date -> weeks.computeIfAbsent(date.with(java.time.DayOfWeek.MONDAY),
                ignored -> new java.util.ArrayList<>()).add(new Day(date, lessons.getOrDefault(date,List.of()))));
        return new Calendar(group.id(),group.name(),weeks.entrySet().stream().map(entry ->
                new Week(entry.getKey().get(java.time.temporal.IsoFields.WEEK_OF_WEEK_BASED_YEAR),entry.getValue())).toList());
    }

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
