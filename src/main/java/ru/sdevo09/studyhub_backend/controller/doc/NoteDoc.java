package ru.sdevo09.studyhub_backend.controller.doc;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.dto.NoteDto;
import ru.sdevo09.studyhub_backend.dto.NotePreviewDto;
import ru.sdevo09.studyhub_backend.dto.UserDto;

import java.util.List;

@Tag(name = "Notes")
public interface NoteDoc {
    @Operation(summary = "Get user's note previews")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Found all notes", content = {
                    @Content(mediaType = "application/json", schema = @Schema(implementation = NotePreviewDto.class)),
            })
    })
    ResponseEntity<List<NotePreviewDto>> getPreviews(@AuthenticationPrincipal
                                                     UserDetailsImpl userDetails);
    @Operation(summary = "Get note by id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Found note", content = {
                    @Content(mediaType = "application/json", schema = @Schema(implementation = NotePreviewDto.class)),
            })
    })
    ResponseEntity<NoteDto> getNote(@AuthenticationPrincipal
                                    UserDetailsImpl userDetails,
                                    @PathVariable int id);

    @Operation(summary = "Create a note")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Note created", content = {
                    @Content(mediaType = "application/json", schema = @Schema),
            })
    })
    ResponseEntity<Void> createNote(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                           @RequestBody NoteDto noteDto);
    @Operation(summary = "Pin a note")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Note created", content = {
                    @Content(mediaType = "application/json", schema = @Schema),
            })
    })
    ResponseEntity<Void> pinNote(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                        @PathVariable int id,
                                        @RequestParam Integer lessonId);
}
