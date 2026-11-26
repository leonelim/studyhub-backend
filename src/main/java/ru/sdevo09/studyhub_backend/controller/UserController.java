package ru.sdevo09.studyhub_backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.dto.UserDto;
import ru.sdevo09.studyhub_backend.exception.NotFoundException;
import ru.sdevo09.studyhub_backend.repository.UserRepository;

import java.util.List;

@Slf4j
@AllArgsConstructor
@RestController
public class UserController {
    private UserRepository userRepository;

    @Operation(summary = "get the current authenticated user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Found the user", content = {
                    @Content(mediaType = "application/json", schema = @Schema(implementation = UserDto.class)),
            })
    })
    @GetMapping("/current-user")
    public UserDto getUser(@AuthenticationPrincipal UserDetailsImpl user) {
        return userRepository.findById(user.getId()).map(use -> new UserDto(use.getId(), use.getLogin()))
                .orElseThrow(NotFoundException::new);
    }

    @Operation(summary = "get all users")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Found the users", content = {
                    @Content(mediaType = "application/json", array = @ArraySchema( schema = @Schema(implementation = UserDto.class))),
            })
    })
    @GetMapping("/users")
    public List<UserDto> getUsers() {
        return userRepository.findUsers().stream().map(user -> new UserDto(user.getId(), user.getLogin())).toList();
    }
}
