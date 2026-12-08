package ru.sdevo09.studyhub_backend.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import ru.sdevo09.studyhub_backend.controller.doc.AuthDoc;
import ru.sdevo09.studyhub_backend.dto.LoginDto;
import ru.sdevo09.studyhub_backend.dto.SessionDto;
import ru.sdevo09.studyhub_backend.service.AuthService;

@AllArgsConstructor
@RestController
public class AuthController implements AuthDoc {
    private final AuthService service;

    @PostMapping("/login")
    public ResponseEntity<SessionDto> login(@RequestBody LoginDto loginDto,
                                      HttpServletRequest request) {
        return service.login(loginDto, request);
    }
}
