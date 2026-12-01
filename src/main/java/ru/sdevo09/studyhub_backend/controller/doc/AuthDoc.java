package ru.sdevo09.studyhub_backend.controller.doc;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestBody;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.dto.CreateUserDto;
import ru.sdevo09.studyhub_backend.dto.LoginDto;
import ru.sdevo09.studyhub_backend.dto.SessionDto;
import ru.sdevo09.studyhub_backend.dto.UserDto;

@Tag(name = "Authentication")
public interface AuthDoc {
    @Operation(summary = "Log in using email and password")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Login success", content = {
                    @Content(mediaType = "application/json", schema = @Schema(implementation = SessionDto.class)
                    , examples = {@ExampleObject(name = "Student", value = "{\n" +
                            "    \"userId\": 2,\n" +
                            "    \"expiresAt\": \"2026-12-02T15:38:28.156461645\"\n" +
                            "}")}),
            }),
            @ApiResponse(responseCode = "401", description = "Login fail", content = @Content)
    })
    ResponseEntity<SessionDto> login(@RequestBody @Valid LoginDto loginDto,
                                     HttpServletRequest request);

    /*
    ResponseEntity<?> createUser(@RequestBody UserDto userDto);

    ResponseEntity<?> changePassword(@RequestBody String password,
                                     @AuthenticationPrincipal UserDetailsImpl userDetails,
                                     HttpServletRequest request);

     */
}
