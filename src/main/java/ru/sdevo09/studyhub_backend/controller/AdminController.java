package ru.sdevo09.studyhub_backend.controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ru.sdevo09.studyhub_backend.controller.doc.AdminDoc;
import ru.sdevo09.studyhub_backend.dto.CreateScheduleEntryDto;
import ru.sdevo09.studyhub_backend.dto.CreateUserDto;
import ru.sdevo09.studyhub_backend.model.User;
import ru.sdevo09.studyhub_backend.repository.ScheduleRepository;
import ru.sdevo09.studyhub_backend.repository.UserRepository;

@RestController
@AllArgsConstructor
public class AdminController implements AdminDoc {
    private UserRepository userRepository;
    private ScheduleRepository scheduleRepository;

    @PostMapping({"/admin/users", "/create-user"})
    @ResponseStatus(HttpStatus.CREATED)
    public int createUser(@Valid @RequestBody CreateUserDto user) {
        if ((user.role() == User.Role.STUDENT || user.role() == User.Role.STUDENT_LEADER)
                && user.groupId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A student needs a group");
        }
        int id = userRepository.createUser(user);
        if (id == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }
        return id;
    }

    @PostMapping("/admin/schedule")
    @ResponseStatus(HttpStatus.CREATED)
    public int createScheduleEntry(@Valid @RequestBody CreateScheduleEntryDto entry) {
        if (!entry.end().isAfter(entry.start())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End time must be after start time");
        }
        return scheduleRepository.createEntry(entry);
    }
}
