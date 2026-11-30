package ru.sdevo09.studyhub_backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.dto.MessageNotificationDto;
import ru.sdevo09.studyhub_backend.model.Message;
import ru.sdevo09.studyhub_backend.repository.MessageRepository;
import ru.sdevo09.studyhub_backend.service.SseService;

import java.util.List;

@RestController
@RequestMapping("/chat")
@AllArgsConstructor
public class ChatController {
    private SseService sseService;
    private MessageRepository messageRepository;

    @GetMapping(value = "/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream() {
        return sseService.subscribe();
    }
    @PostMapping()
    public void sendMessage(@AuthenticationPrincipal UserDetailsImpl userDetails,
                            @RequestBody Message message) {
        messageRepository.save(message);
        sseService.sendEventToAll("messageReceived",
                new MessageNotificationDto(message.channelId()));
    }
    @GetMapping("/{channelId}")
    public List<Message> getMessages(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                     @PathVariable int channelId) {
        return messageRepository.findByChannelId(channelId);
    }
}
