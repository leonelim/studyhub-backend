package ru.sdevo09.studyhub_backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.java.Log;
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
import ru.sdevo09.studyhub_backend.dto.CreateUserDto;
import ru.sdevo09.studyhub_backend.dto.LoginDto;
import ru.sdevo09.studyhub_backend.model.User;
import ru.sdevo09.studyhub_backend.repository.UserRepository;

@Slf4j
@AllArgsConstructor
@RestController
@Tag(name = "Authentication")
public class AuthController {
    private AuthenticationManager authenticationManager;
    private UserRepository userRepository;

    @Operation(summary = "Log in using id and password")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Login success"),
            @ApiResponse(responseCode = "401", description = "Login fail")
    })
    @PostMapping("/login")
    public ResponseEntity<Void> login(@RequestBody @Valid LoginDto loginDto,
                                      HttpServletRequest request) {
        Authentication authentication = UsernamePasswordAuthenticationToken.unauthenticated(loginDto.login(), loginDto.password());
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
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED.value()).build();
    }
    @PostMapping("/create-user")
    public ResponseEntity<?> createUser(@RequestBody CreateUserDto createUserDto) {
        User user = new User(createUserDto.id(), createUserDto.login(), createUserDto.password(),
                createUserDto.name(), createUserDto.surname(), createUserDto.middleName(), createUserDto.role());
        log.info(createUserDto.toString());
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
