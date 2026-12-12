package ru.sdevo09.studyhub_backend.controller.doc;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.dto.NoteDto;
import ru.sdevo09.studyhub_backend.dto.NoteBlockDto;
import ru.sdevo09.studyhub_backend.dto.NotePreviewDto;
import ru.sdevo09.studyhub_backend.dto.TopicDto;

import java.util.List;

@Tag(name = "Notes")
public interface NoteDoc {
    @Operation(summary = "Get user's note previews")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Found all notes", content = {
                    @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = NotePreviewDto.class))),
            })
    })
    ResponseEntity<List<NotePreviewDto>> getPreviews(@AuthenticationPrincipal
                                                     UserDetailsImpl userDetails);
    @Operation(summary = "Get note by id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Found note", content = {
                    @Content(mediaType = "application/json", schema = @Schema(implementation = NoteDto.class)),
            })
    })
    ResponseEntity<NoteDto> getNote(@AuthenticationPrincipal
                                    UserDetailsImpl userDetails,
                                    @PathVariable int id);

    @Operation(summary = "Create a note")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Returns the created note ID", content = {
                    @Content(mediaType = "application/json", schema = @Schema
                    ),
            })
    })
    ResponseEntity<Integer> createNote(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                    @io.swagger.v3.oas.annotations.parameters.RequestBody(
                                            description = "",
                                            required = true,
                                            content = @Content(
                                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                                    schema = @Schema(implementation = NoteDto.class),
                                                    examples = {
                                                            @ExampleObject(
                                                                    name = "NoteDto",
                                                                    summary = "NoteDto",
                                                                    value = """
                                                                            {"title":"Physics","text":"Review the course notes.",
                                                                             "emoji":"🦊","lesson_id":1}
                                                                            """
                                                            )
                                                    }
                                            )
                                    )
                                    NoteDto noteDto);
    @Operation(summary = "Link a note to a lesson")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lesson association saved", content = @Content)
    })
    ResponseEntity<Void> pinNote(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                        @Parameter(example = "3") @PathVariable int id,
                                        @Parameter(example = "5") @RequestParam Integer lessonId);
    @Operation(summary = "Get previews by topic")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Note created", content = {
                    @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = NotePreviewDto.class))),
            })
    })
    ResponseEntity<List<NotePreviewDto>> getPreviewsByTopic(@AuthenticationPrincipal
                                                            UserDetailsImpl userDetails,
                                                            @PathVariable int topicId);
    @Operation(summary = "Create a note topic")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Returns the created note topic ID", content = {
                    @Content(mediaType = "application/json", schema = @Schema),
            })
    })
    Integer createTopic(@AuthenticationPrincipal UserDetailsImpl userDetails,
                     @io.swagger.v3.oas.annotations.parameters.RequestBody(
                             description = "",
                             required = true,
                             content = @Content(
                                     mediaType = MediaType.APPLICATION_JSON_VALUE,
                                     schema = @Schema(implementation = TopicDto.class),
                                     examples = {
                                             @ExampleObject(
                                                     name = "TopicDto",
                                                     summary = "TopicDto",
                                                     value = "{\"title\": \"Атмосферная физика\"}"
                                             )
                                     }
                             )
                     )
                     @RequestBody TopicDto topicDto);
    @Operation(summary = "Get topics")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Note created", content = {
                    @Content(mediaType = "application/json", schema = @Schema),
            })
    })
    ResponseEntity<List<TopicDto>> getTopics(@AuthenticationPrincipal
                                             UserDetailsImpl userDetails);

    @Operation(summary = "Assign or remove a note topic",
            description = "Pass topicId to assign the note to a topic, or omit it to remove the association. Changing or removing the topic clears its topic pin.")
    @ApiResponse(responseCode = "204", description = "Topic association updated", content = @Content)
    @ApiResponse(responseCode = "404", description = "Note or topic unavailable", content = @Content)
    void setTopic(@AuthenticationPrincipal UserDetailsImpl userDetails,
                  @Parameter(example = "3") @PathVariable int id,
                  @Parameter(example = "2") @RequestParam(required = false) Integer topicId);

    @Operation(summary = "Pin or unpin a note in the main list")
    @ApiResponse(responseCode = "204", description = "Pin preference saved", content = @Content)
    @ApiResponse(responseCode = "404", description = "Note unavailable", content = @Content)
    void setPinned(@AuthenticationPrincipal UserDetailsImpl userDetails,
                   @Parameter(example = "3") @PathVariable int id,
                   @Parameter(description = "Use true to pin and false to unpin.", examples = {
                           @ExampleObject(name = "Pin", value = "true"),
                           @ExampleObject(name = "Unpin", value = "false")
                   }) @RequestParam boolean pinned);

    @Operation(summary = "Pin or unpin a note within its topic",
            description = "The note must already belong to this topic. This operation changes only the topic pin.")
    @ApiResponse(responseCode = "204", description = "Topic pin preference saved", content = @Content)
    @ApiResponse(responseCode = "404", description = "Note unavailable in this topic", content = @Content)
    void setTopicPinned(@AuthenticationPrincipal UserDetailsImpl userDetails,
                        @Parameter(example = "2") @PathVariable int topicId,
                        @Parameter(example = "3") @PathVariable int id,
                        @Parameter(description = "Use true to pin and false to unpin.", examples = {
                                @ExampleObject(name = "Pin", value = "true"),
                                @ExampleObject(name = "Unpin", value = "false")
                        }) @RequestParam boolean pinned);

    @Operation(summary = "List blocks in a personal note", description = "Blocks are ordered by position.")
    List<NoteBlockDto> getBlocks(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                @Parameter(example = "3") @PathVariable int id);

    @Operation(summary = "Create a block in a personal note")
    @ApiResponse(responseCode = "201", description = "Returns the created block ID")
    @ApiResponse(responseCode = "404", description = "Note unavailable", content = @Content)
    @ApiResponse(responseCode = "409", description = "A block already uses this position", content = @Content)
    int createBlock(@AuthenticationPrincipal UserDetailsImpl userDetails,
                    @Parameter(example = "3") @PathVariable int id,
                    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = NoteBlockDto.class),
                                    examples = @ExampleObject(value = """
                                            {"position":0,"title":"Definitions","text":"Review the key terms.","emoji":"📚"}
                                            """)))
                    NoteBlockDto block);

    @Operation(summary = "Delete a block from a personal note")
    @ApiResponse(responseCode = "204", description = "Block deleted", content = @Content)
    @ApiResponse(responseCode = "404", description = "Block unavailable in this note", content = @Content)
    void deleteBlock(@AuthenticationPrincipal UserDetailsImpl userDetails,
                     @Parameter(example = "3") @PathVariable int id,
                     @Parameter(example = "7") @PathVariable int blockId);

    @Operation(summary = "Delete a personal note and its blocks")
    @ApiResponse(responseCode = "204", description = "Note deleted", content = @Content)
    @ApiResponse(responseCode = "404", description = "Note unavailable", content = @Content)
    void deleteNote(@AuthenticationPrincipal UserDetailsImpl userDetails,
                    @Parameter(example = "3") @PathVariable int id);

    @Operation(summary = "Delete a personal note topic", description = "The notes stay in the user's main list.")
    @ApiResponse(responseCode = "204", description = "Topic deleted", content = @Content)
    @ApiResponse(responseCode = "404", description = "Topic unavailable", content = @Content)
    void deleteTopic(@AuthenticationPrincipal UserDetailsImpl userDetails,
                     @Parameter(example = "2") @PathVariable int topicId);
}
