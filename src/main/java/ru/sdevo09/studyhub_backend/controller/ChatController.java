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
import ru.sdevo09.studyhub_backend.repository.MessageRepository;
import ru.sdevo09.studyhub_backend.repository.StudentRepository;
import ru.sdevo09.studyhub_backend.service.SseService;

import java.util.List;

@RestController
@RequestMapping("/channels")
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

    @PostMapping("/messages")
    public void sendMessage(@AuthenticationPrincipal UserDetailsImpl userDetails,
                            @RequestBody MessageDto messageDto) {
        var message = domainMapper.toDomain(messageDto);
        if (message.text() == null || message.text().isBlank()) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST);
        }
        int id = messageRepository.save(message, userDetails.getId());
        sseService.sendEventToAll("messageReceived",
                new MessageNotificationDto(id, message.channelId()));
    }

    @GetMapping("/{channelId}/messages")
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

    @GetMapping("/{channelId}")
    public ChannelDto getChannel(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                 @PathVariable int channelId) {
        int id = userDetails.getId();
        return messageRepository.findChannel(channelId).get();
    }

    @GetMapping("/messages/{id}")
    public MessageDto getMessage(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                 @PathVariable int id) {
        return dtoMapper.toDto(messageRepository.findById(id).get());
    }
}
