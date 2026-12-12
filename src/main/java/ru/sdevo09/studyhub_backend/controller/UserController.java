package ru.sdevo09.studyhub_backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.controller.doc.UserDoc;
import ru.sdevo09.studyhub_backend.dto.UserDto;
import ru.sdevo09.studyhub_backend.dto.GroupMemberDto;
import ru.sdevo09.studyhub_backend.dto.ProfileDto;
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

    @GetMapping("/me")
    public ResponseEntity<UserDto> getUser(@AuthenticationPrincipal UserDetailsImpl user) {
        return ResponseEntity.ok(userRepository.findById(user.getId()).map(use -> dtoMapper.toDto(use))
                .orElseThrow(NotFoundException::new));
    }

    @GetMapping("/me/profile")
    public ProfileDto getProfile(@AuthenticationPrincipal UserDetailsImpl user) {
        return userRepository.findProfile(user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/me/group-members")
    public List<GroupMemberDto> getGroupMembers(@AuthenticationPrincipal UserDetailsImpl user) {
        return userRepository.findGroupMembers(user.getId());
    }

    @PutMapping("/picture")
    public ResponseEntity<Void> changeProfilePicture(@AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam MultipartFile file) {
        imageStorageService.saveImage(userDetails.getId(), file);
        return ResponseEntity.status(204).build();
    }
}
