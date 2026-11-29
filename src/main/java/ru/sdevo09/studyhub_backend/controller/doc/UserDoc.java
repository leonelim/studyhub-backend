package ru.sdevo09.studyhub_backend.controller.doc;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.dto.UserDto;

import java.util.List;

public interface UserDoc {
    @Operation(summary = "get the current authenticated user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Found the user", content = {
                    @Content(mediaType = "application/json", schema = @Schema(implementation = UserDto.class)),
            })
    })
    UserDto getUser(@AuthenticationPrincipal UserDetailsImpl user);
    @Operation(summary = "get all users")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Found the users", content = {
                    @Content(mediaType = "application/json", array = @ArraySchema( schema = @Schema(implementation = UserDto.class))),
            })
    })
    List<UserDto> getUsers();
}
