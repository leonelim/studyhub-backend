package ru.sdevo09.studyhub_backend.controller.doc;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.dto.GroupMemberDto;
import ru.sdevo09.studyhub_backend.dto.ProfileDto;
import ru.sdevo09.studyhub_backend.dto.UserDto;

import java.util.List;

@Tag(name = "Users")
public interface UserDoc {
    @Operation(summary = "Get the current authenticated user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Found the user", content = {
                    @Content(mediaType = "application/json", schema = @Schema(implementation = UserDto.class)),
            })
    })
    ResponseEntity<UserDto> getUser(@AuthenticationPrincipal UserDetailsImpl user);

    @Operation(summary = "Get the current user's study profile",
            description = "Returns the study form, faculty and average grade when available.")
    @ApiResponse(responseCode = "200", description = "Current user's profile")
    @ApiResponse(responseCode = "404", description = "Profile not found", content = @Content)
    ProfileDto getProfile(@AuthenticationPrincipal UserDetailsImpl user);

    @Operation(summary = "List members of the current user's group",
            description = "Returns an empty list when the current user has no study group.")
    @ApiResponse(responseCode = "200", description = "Current user's group members")
    List<GroupMemberDto> getGroupMembers(@AuthenticationPrincipal UserDetailsImpl user);
    @Operation(summary = "Change the profile picture of the user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Profile picture changed successfully")
    })
    ResponseEntity<Void> changeProfilePicture(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                              @Parameter(description = "File", required = true)
                                              @RequestPart MultipartFile file);
}
