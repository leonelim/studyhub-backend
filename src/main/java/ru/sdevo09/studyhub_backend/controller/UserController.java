package ru.sdevo09.studyhub_backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.controller.doc.UserDoc;
import ru.sdevo09.studyhub_backend.dto.UserDto;
import ru.sdevo09.studyhub_backend.service.ImageStorageService;
import ru.sdevo09.studyhub_backend.service.UserService;

@AllArgsConstructor
@RestController
@RequestMapping("/users")
public class UserController implements UserDoc {
    private final UserService userService;
    private ImageStorageService imageStorageService;

    @GetMapping("/me")
    public ResponseEntity<UserDto> getUser(@AuthenticationPrincipal UserDetailsImpl user) {
        return ResponseEntity.ok(userService.findUser(user.getId()));
    }

    @GetMapping("/pictures/{key}")
    public ResponseEntity<byte[]> picture(@PathVariable String key) {
        return imageStorageService.picture(key);
    }

    @PutMapping("/picture")
    public ResponseEntity<Void> changeProfilePicture(@AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestPart("file") MultipartFile file) {
        imageStorageService.saveImage(userDetails.getId(), file);
        return ResponseEntity.status(204).build();
    }
}
