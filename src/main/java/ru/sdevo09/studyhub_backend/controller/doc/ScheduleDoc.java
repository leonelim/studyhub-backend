package ru.sdevo09.studyhub_backend.controller.doc;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.dto.NotePreviewDto;
import ru.sdevo09.studyhub_backend.dto.ScheduleEntryDto;
import ru.sdevo09.studyhub_backend.dto.ScheduleEntryPreviewDto;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Schedule")
public interface ScheduleDoc {
    @Operation(summary = "Get schedule")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Found schedule", content = {
                    @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = ScheduleEntryDto.class))),
            })
    })
    ResponseEntity<List<ScheduleEntryDto>> getEntries(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                                      @RequestParam LocalDate from,
                                                      @RequestParam LocalDate to);
    @Operation(summary = "Get schedule previews")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Found schedule", content = {
                    @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = ScheduleEntryPreviewDto.class))),
            })
    })
    ResponseEntity<List<ScheduleEntryPreviewDto>> getPreviews(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                                              @RequestParam LocalDate from,
                                                              @RequestParam LocalDate to);
    @Operation(summary = "Get schedule previews for another group")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Found schedule", content = {
                    @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = ScheduleEntryDto.class)))
            })
    })
    ResponseEntity<List<ScheduleEntryDto>> getEntriesForGroup(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                                              @PathVariable int groupId,
                                                              @RequestParam LocalDate from,
                                                              @RequestParam LocalDate to);
    @Operation(summary = "Get schedule previews for another group")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Found schedule", content = {
                    @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = ScheduleEntryDto.class)))
            })
    })
    ResponseEntity<List<ScheduleEntryDto>> getEntriesForGroupName(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                                                  @RequestParam String name,
                                                                  @RequestParam LocalDate from,
                                                                  @RequestParam LocalDate to);
}
