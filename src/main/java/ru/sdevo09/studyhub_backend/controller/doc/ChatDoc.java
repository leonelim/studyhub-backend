package ru.sdevo09.studyhub_backend.controller.doc;

import io.swagger.v3.oas.annotations.Operation;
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
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.dto.ChannelDto;
import ru.sdevo09.studyhub_backend.dto.MessageDto;

import java.util.List;

@Tag(name = "Channels")
public interface ChatDoc {
    @Operation(summary = "Establish an SSE connection")
    SseEmitter stream();
    @Operation(summary = "Send a message to a channel (Teacher role)")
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

    @Operation(summary = "Get channels")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Found all channels", content = {
                    @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = ChannelDto.class))),
            })
    })
    List<ChannelDto> getChannels(@AuthenticationPrincipal UserDetailsImpl userDetails);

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
}
