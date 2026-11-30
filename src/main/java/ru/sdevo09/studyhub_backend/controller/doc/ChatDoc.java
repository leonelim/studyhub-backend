package ru.sdevo09.studyhub_backend.controller.doc;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.dto.ChannelDto;
import ru.sdevo09.studyhub_backend.dto.MessageDto;

import java.util.List;

@Tag(name = "Chat")
public interface ChatDoc {
    @Operation(summary = "Establish an SSE connection")
    SseEmitter stream();
    @Operation(summary = "Send a message to a channel (Teacher role)")
    void sendMessage(@AuthenticationPrincipal UserDetailsImpl userDetails,
                            @RequestBody MessageDto messageDto);
    @Operation(summary = "Get all messages for a chat")
    List<MessageDto> getMessages(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                 @PathVariable int channelId);
    @Operation(summary = "Get channels")
    List<ChannelDto> getChannels(@AuthenticationPrincipal UserDetailsImpl userDetails);
}
