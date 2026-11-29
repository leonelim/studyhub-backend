package ru.sdevo09.studyhub_backend.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.controller.doc.AuthDoc;
import ru.sdevo09.studyhub_backend.dto.LoginDto;
import ru.sdevo09.studyhub_backend.dto.SessionDto;
import ru.sdevo09.studyhub_backend.dto.UserDto;
import ru.sdevo09.studyhub_backend.mapper.DomainMapper;
import ru.sdevo09.studyhub_backend.model.User;
import ru.sdevo09.studyhub_backend.repository.UserRepository;

import java.time.LocalDateTime;

@Slf4j
@AllArgsConstructor
@RestController
@Tag(name = "Authentication")
public class AuthController implements AuthDoc {
    private AuthenticationManager authenticationManager;
    private UserRepository userRepository;
    private DomainMapper domainMapper;

    @PostMapping("/login")
    public ResponseEntity<SessionDto> login(@RequestBody @Valid LoginDto loginDto,
                                      HttpServletRequest request) {
        Authentication authentication = UsernamePasswordAuthenticationToken.unauthenticated(loginDto.email(), loginDto.password());
        Authentication response = authenticationManager.authenticate(authentication);
        log.debug(response.toString());
        if (response.isAuthenticated()) {
            SecurityContext securityContext = SecurityContextHolder.getContext();
            securityContext.setAuthentication(response);
            HttpSession session = request.getSession(true);
            session.setAttribute(
                    HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                    securityContext
            );
            User user = userRepository.findByEmail(loginDto.email()).get();
            SessionDto sessionDto = new SessionDto(user.getId(), LocalDateTime.now().plusDays(1));
            return ResponseEntity.ok(sessionDto);
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED.value()).build();
    }
    @PostMapping("/create-user")
    public ResponseEntity<?> createUser(@RequestBody @Valid UserDto userDto) {
        User user = domainMapper.toDomain(userDto);
        userRepository.saveUser(user);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody String password,
                                            @AuthenticationPrincipal UserDetailsImpl userDetails,
                                            HttpServletRequest request) {
        userRepository.changePassword(userDetails.getId(), password);
        var token = UsernamePasswordAuthenticationToken.unauthenticated(userDetails.getId(), password);
        Authentication authentication = authenticationManager.authenticate(token);
        HttpSession session = request.getSession();
        SecurityContext securityContext = SecurityContextHolder.getContext();
        securityContext.setAuthentication(authentication);
        session.setAttribute(
                HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                securityContext
        );
        return ResponseEntity.ok().build();
    }

}
