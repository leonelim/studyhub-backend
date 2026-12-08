package ru.sdevo09.studyhub_backend.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.IsoFields;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.dto.Calendar;
import ru.sdevo09.studyhub_backend.dto.Day;
import ru.sdevo09.studyhub_backend.dto.ScheduleEntryDto;
import ru.sdevo09.studyhub_backend.dto.ScheduleEntryPreviewDto;
import ru.sdevo09.studyhub_backend.dto.Week;
import ru.sdevo09.studyhub_backend.model.User;
import ru.sdevo09.studyhub_backend.repository.ScheduleRepository;
import ru.sdevo09.studyhub_backend.repository.StudentRepository;
import ru.sdevo09.studyhub_backend.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class ScheduleService {
    private final StudyDirectoryService directory;
    private final ScheduleRepository scheduleRepository;
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;

    public Calendar weeks(UserDetailsImpl user, String query, LocalDate from, LocalDate to) {
        var group = directory.group(user, query);
        if (to.isBefore(from) || to.isAfter(from.plusYears(1))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        var lessons = scheduleRepository.findEntriesBetween(group.id(), from, to).stream()
                .sorted(Comparator.comparing(ScheduleEntryDto::getStart).thenComparingInt(ScheduleEntryDto::getId))
                .collect(Collectors.groupingBy(ScheduleEntryDto::getDate));
        var weeks = new LinkedHashMap<LocalDate,List<Day>>();
        from.datesUntil(to.plusDays(1)).forEach(date -> weeks.computeIfAbsent(date.with(DayOfWeek.MONDAY),
                ignored -> new ArrayList<>()).add(new Day(date, lessons.getOrDefault(date,List.of()))));
        return new Calendar(group.id(),group.name(),weeks.entrySet().stream().map(entry ->
                new Week(entry.getKey().get(IsoFields.WEEK_OF_WEEK_BASED_YEAR),entry.getValue())).toList());
    }

    private Optional<Integer> studentGroup(int userId) {
        User user = userRepository.findById(userId).orElseThrow();
        if (user.getRole() == User.Role.STUDENT || user.getRole() == User.Role.STUDENT_LEADER) {
            return Optional.of(studentRepository.findGroupIdById(userId));
        }
        return Optional.empty();
    }

    public Optional<List<ScheduleEntryDto>> getEntries(int userId, LocalDate from, LocalDate to) {
        return studentGroup(userId).map(groupId -> scheduleRepository.findEntriesBetween(groupId, from, to));
    }

    public Optional<List<ScheduleEntryPreviewDto>> getPreviews(int userId, LocalDate from, LocalDate to) {
        return studentGroup(userId).map(groupId -> scheduleRepository.findPreviewEntriesBetween(groupId, from, to));
    }

    public List<ScheduleEntryDto> getEntriesForGroup(int groupId, LocalDate from, LocalDate to) {
        return scheduleRepository.findEntriesBetween(groupId, from, to);
    }
}
