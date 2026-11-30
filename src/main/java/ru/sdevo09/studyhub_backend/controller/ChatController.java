package ru.sdevo09.studyhub_backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.controller.doc.ChatDoc;
import ru.sdevo09.studyhub_backend.dto.ChannelDto;
import ru.sdevo09.studyhub_backend.dto.MessageDto;
import ru.sdevo09.studyhub_backend.dto.MessageNotificationDto;
import ru.sdevo09.studyhub_backend.mapper.DomainMapper;
import ru.sdevo09.studyhub_backend.mapper.DtoMapper;
import ru.sdevo09.studyhub_backend.model.Message;
import ru.sdevo09.studyhub_backend.repository.MessageRepository;
import ru.sdevo09.studyhub_backend.repository.StudentRepository;
import ru.sdevo09.studyhub_backend.repository.UserRepository;
import ru.sdevo09.studyhub_backend.service.SseService;
import ru.sdevo09.studyhub_backend.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/chat")
@AllArgsConstructor
public class ChatController implements ChatDoc {
    private SseService sseService;
    private MessageRepository messageRepository;
    private DtoMapper dtoMapper;
    private DomainMapper domainMapper;
    private StudentRepository studentRepository;

    @GetMapping(value = "/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream() {
        return sseService.subscribe();
    }

    @PostMapping()
    public void sendMessage(@AuthenticationPrincipal UserDetailsImpl userDetails,
                            @RequestBody MessageDto messageDto) {
        var message = domainMapper.toDomain(messageDto);
        messageRepository.save(message);
        sseService.sendEventToAll("messageReceived",
                new MessageNotificationDto(message.channelId()));
    }

    @GetMapping("/{channelId}")
    public List<MessageDto> getMessages(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                        @PathVariable int channelId) {
        return messageRepository.findByChannelId(channelId).stream().map(dtoMapper::toDto).toList();
    }

    @GetMapping
    public List<ChannelDto> getChannels(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        int id = userDetails.getId();
        int groupId = studentRepository.findGroupIdById(id);
        return messageRepository.findChannels(groupId);
    }
}
