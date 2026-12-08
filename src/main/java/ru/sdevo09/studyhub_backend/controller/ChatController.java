package ru.sdevo09.studyhub_backend.controller;

import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.controller.doc.ChatDoc;
import ru.sdevo09.studyhub_backend.dto.ChannelDto;
import ru.sdevo09.studyhub_backend.dto.MessageDto;
import ru.sdevo09.studyhub_backend.service.ChatMessageService;

@RestController
@RequestMapping("/channels")
@AllArgsConstructor
public class ChatController implements ChatDoc {
    private final ChatMessageService service;

    @GetMapping(value = "/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream() {
        return service.stream();
    }

    @PostMapping("/messages")
    public void sendMessage(@AuthenticationPrincipal UserDetailsImpl userDetails,
                            @RequestBody MessageDto messageDto) {
        service.sendMessage(userDetails, messageDto);
    }

    @GetMapping("/{channelId}/messages")
    public List<MessageDto> getMessages(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                        @PathVariable int channelId) {
        return service.getMessages(channelId);
    }

    @GetMapping
    public List<ChannelDto> getChannels(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        return service.getChannels(userDetails);
    }

    @GetMapping("/{channelId}")
    public ChannelDto getChannel(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                 @PathVariable int channelId) {
        return service.getChannel(channelId);
    }

    @GetMapping("/messages/{id}")
    public MessageDto getMessage(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                 @PathVariable int id) {
        return service.getMessage(id);
    }
}
