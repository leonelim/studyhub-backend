package ru.sdevo09.studyhub_backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.controller.doc.UserDoc;
import ru.sdevo09.studyhub_backend.dto.UserDto;
import ru.sdevo09.studyhub_backend.exception.NotFoundException;
import ru.sdevo09.studyhub_backend.mapper.DomainMapper;
import ru.sdevo09.studyhub_backend.mapper.DtoMapper;
import ru.sdevo09.studyhub_backend.repository.UserRepository;

import java.util.List;

@AllArgsConstructor
@RestController
public class UserController implements UserDoc {
    private UserRepository userRepository;
    private DtoMapper dtoMapper;

    @GetMapping("/current-user")
    public UserDto getUser(@AuthenticationPrincipal UserDetailsImpl user) {
        return userRepository.findById(user.getId()).map(use -> dtoMapper.toDto(use))
                .orElseThrow(NotFoundException::new);
    }

    @GetMapping("/users")
    public List<UserDto> getUsers() {
        return userRepository.findUsers().stream().map(user -> dtoMapper.toDto(user)).toList();
    }
}
