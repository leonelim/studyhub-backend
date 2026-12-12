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
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.dto.ChannelDto;
import ru.sdevo09.studyhub_backend.dto.ChatTopicDto;
import ru.sdevo09.studyhub_backend.dto.CreateChannelDto;
import ru.sdevo09.studyhub_backend.dto.MessageDto;

import java.util.List;

@Tag(name = "Channels")
public interface ChatDoc {
    @Operation(summary = "Establish an SSE connection")
    SseEmitter stream();
    @Operation(summary = "Send a message to a channel",
            description = "Only the channel's teacher and the leader of the channel's group can send messages.")
    @ApiResponse(responseCode = "200", description = "Message sent")
    @ApiResponse(responseCode = "403", description = "The user cannot post to this channel", content = @Content)
    void sendMessage(@AuthenticationPrincipal UserDetailsImpl userDetails,
                     @io.swagger.v3.oas.annotations.parameters.RequestBody(
                             description = "",
                             required = true,
                             content = @Content(
                                     mediaType = MediaType.APPLICATION_JSON_VALUE,
                                     schema = @Schema(implementation = MessageDto.class),
                                     examples = {
                                             @ExampleObject(
                                                     name = "MessageDto",
                                                     summary = "MessageDto",
                                                     value = "{\n" +
                                                             "  \"channelId\": 1,\n" +
                                                             "  \"priority\": \"LOW\",\n" +
                                                             "  \"text\": \"hello\"\n" +
                                                             "}"
                                             )
                                     }
                             )
                     )
                     @RequestBody MessageDto messageDto);
    @Operation(summary = "Get all messages for a chat")
    List<MessageDto> getMessages(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                 @PathVariable int channelId);

    @Operation(summary = "Get channels",
            description = "Filter by the current user's archive status. Omit archived to return all accessible channels.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Found all channels", content = {
                    @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = ChannelDto.class))),
            })
    })
    List<ChannelDto> getChannels(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                @Parameter(description = "Use true for archived channels and false for active channels.",
                                        examples = {
                                                @ExampleObject(name = "Archived", value = "true"),
                                                @ExampleObject(name = "Active", value = "false")
                                        }) @RequestParam(required = false) Boolean archived);

    @Operation(summary = "Get one channel")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Found channel", content = {
                    @Content(mediaType = "application/json", schema = @Schema(implementation = ChannelDto.class)),
            })
    })
    ChannelDto getChannel(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                 @PathVariable int channelId);

    @Operation(summary = "Get message")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Found channel", content = {
                    @Content(mediaType = "application/json", schema = @Schema(implementation = MessageDto.class)),
            })
    })
    MessageDto getMessage(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                 @PathVariable int id);

    @Operation(summary = "Create a channel", description = "Requires TEACHER. The current user becomes the channel's teacher.")
    @ApiResponse(responseCode = "201", description = "Returns the created channel ID")
    @ApiResponse(responseCode = "403", description = "Teacher role required", content = @Content)
    int createChannel(@AuthenticationPrincipal UserDetailsImpl userDetails,
                      @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                              content = @Content(mediaType = "application/json",
                                      schema = @Schema(implementation = CreateChannelDto.class),
                                      examples = @ExampleObject(value = """
                                              {"groupId":1,"subjectId":3,"title":"Mathematics announcements"}
                                              """)))
                      CreateChannelDto channel);

    @Operation(summary = "Create a personal channel topic")
    @ApiResponse(responseCode = "201", description = "Returns the created topic ID")
    int createTopic(@AuthenticationPrincipal UserDetailsImpl userDetails,
                    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = ChatTopicDto.class),
                                    examples = @ExampleObject(value = """
                                            {"name":"Semester announcements"}
                                            """)))
                    ChatTopicDto topic);

    @Operation(summary = "List personal channel topics")
    List<ChatTopicDto> getTopics(@AuthenticationPrincipal UserDetailsImpl userDetails);

    @Operation(summary = "Delete a personal channel topic")
    @ApiResponse(responseCode = "204", description = "Topic deleted", content = @Content)
    @ApiResponse(responseCode = "404", description = "Topic not found for the current user", content = @Content)
    void deleteTopic(@AuthenticationPrincipal UserDetailsImpl userDetails,
                     @Parameter(example = "2") @PathVariable int topicId);

    @Operation(summary = "Add a channel to a personal topic",
            description = "The topic must belong to the current user, who must have access to the channel.")
    @ApiResponse(responseCode = "204", description = "Channel added to the topic", content = @Content)
    @ApiResponse(responseCode = "404", description = "Channel or topic unavailable", content = @Content)
    void attachChannel(@AuthenticationPrincipal UserDetailsImpl userDetails,
                       @Parameter(example = "2") @PathVariable int topicId,
                       @Parameter(example = "1") @PathVariable int channelId);

    @Operation(summary = "Remove a channel from a personal topic",
            description = "Removes the association and any pin in that topic.")
    @ApiResponse(responseCode = "204", description = "Channel removed from the topic", content = @Content)
    @ApiResponse(responseCode = "404", description = "Channel association unavailable in this topic", content = @Content)
    void detachChannel(@AuthenticationPrincipal UserDetailsImpl userDetails,
                       @Parameter(example = "2") @PathVariable int topicId,
                       @Parameter(example = "1") @PathVariable int channelId);

    @Operation(summary = "List channels in a personal topic")
    List<ChannelDto> getChannelsByTopic(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                       @Parameter(example = "2") @PathVariable int topicId);

    @Operation(summary = "Archive or unarchive a channel for the current user")
    @ApiResponse(responseCode = "204", description = "Archive preference saved", content = @Content)
    @ApiResponse(responseCode = "404", description = "Channel unavailable", content = @Content)
    void setArchived(@AuthenticationPrincipal UserDetailsImpl userDetails,
                     @Parameter(example = "1") @PathVariable int channelId,
                     @Parameter(description = "Use true to archive and false to unarchive.", examples = {
                             @ExampleObject(name = "Archive", value = "true"),
                             @ExampleObject(name = "Unarchive", value = "false")
                     }) @RequestParam boolean archived);

    @Operation(summary = "Pin or unpin a channel for the current user")
    @ApiResponse(responseCode = "204", description = "Pin preference saved", content = @Content)
    @ApiResponse(responseCode = "404", description = "Channel unavailable", content = @Content)
    void setPinned(@AuthenticationPrincipal UserDetailsImpl userDetails,
                   @Parameter(example = "1") @PathVariable int channelId,
                   @Parameter(description = "Use true to pin and false to unpin.", examples = {
                           @ExampleObject(name = "Pin", value = "true"),
                           @ExampleObject(name = "Unpin", value = "false")
                   }) @RequestParam boolean pinned);
}
