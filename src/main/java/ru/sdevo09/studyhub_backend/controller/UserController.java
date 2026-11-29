package ru.sdevo09.studyhub_backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.controller.doc.UserDoc;
import ru.sdevo09.studyhub_backend.dto.UserDto;
import ru.sdevo09.studyhub_backend.exception.NotFoundException;
import ru.sdevo09.studyhub_backend.mapper.DtoMapper;
import ru.sdevo09.studyhub_backend.repository.UserRepository;
import ru.sdevo09.studyhub_backend.service.ImageStorageService;

import java.util.List;

@AllArgsConstructor
@RestController
@RequestMapping("/users")
public class UserController implements UserDoc {
    private UserRepository userRepository;
    private ImageStorageService imageStorageService;
    private DtoMapper dtoMapper;

    @GetMapping("/current")
    public UserDto getUser(@AuthenticationPrincipal UserDetailsImpl user) {
        return userRepository.findById(user.getId()).map(use -> dtoMapper.toDto(use))
                .orElseThrow(NotFoundException::new);
    }

    @GetMapping("/users")
    public List<UserDto> getUsers() {
        return userRepository.findUsers().stream().map(user -> dtoMapper.toDto(user)).toList();
    }
    @PostMapping("/picture")
    public ResponseEntity<Void> changeProfilePicture(@AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam MultipartFile file) {
        imageStorageService.saveImage(userDetails.getId(), file);
        return ResponseEntity.ok().build();
    }
}
