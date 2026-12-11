package ru.sdevo09.studyhub_backend.controller;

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

import java.time.LocalDateTime;

@Slf4j
@AllArgsConstructor
@RestController
public class AuthController implements AuthDoc {
    private AuthenticationManager authenticationManager;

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
            var user = (UserDetailsImpl) response.getPrincipal();
            SessionDto sessionDto = new SessionDto(user.getId(), LocalDateTime.now().plusDays(1));
            return ResponseEntity.ok(sessionDto);
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED.value()).build();
    }
}
