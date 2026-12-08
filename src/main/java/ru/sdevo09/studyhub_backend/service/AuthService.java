package ru.sdevo09.studyhub_backend.service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.Validator;
import org.springframework.web.server.ResponseStatusException;
import ru.sdevo09.studyhub_backend.dto.LoginDto;
import ru.sdevo09.studyhub_backend.dto.SessionDto;
import ru.sdevo09.studyhub_backend.model.User;
import ru.sdevo09.studyhub_backend.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final Validator validator;

    public ResponseEntity<SessionDto> login(LoginDto loginDto, HttpServletRequest request) {
        var errors = new BeanPropertyBindingResult(loginDto, "loginDto");
        validator.validate(loginDto, errors);
        if (errors.hasErrors()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        Authentication authentication = UsernamePasswordAuthenticationToken.unauthenticated(loginDto.email(), loginDto.password());
        Authentication response = authenticationManager.authenticate(authentication);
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
}
