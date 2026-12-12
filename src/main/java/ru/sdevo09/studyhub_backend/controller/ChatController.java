package ru.sdevo09.studyhub_backend.controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.controller.doc.ChatDoc;
import ru.sdevo09.studyhub_backend.dto.ChannelDto;
import ru.sdevo09.studyhub_backend.dto.ChatTopicDto;
import ru.sdevo09.studyhub_backend.dto.CreateChannelDto;
import ru.sdevo09.studyhub_backend.dto.MessageDto;
import ru.sdevo09.studyhub_backend.dto.MessageNotificationDto;
import ru.sdevo09.studyhub_backend.mapper.DomainMapper;
import ru.sdevo09.studyhub_backend.mapper.DtoMapper;
import ru.sdevo09.studyhub_backend.repository.MessageRepository;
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

    @GetMapping(value = "/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream() {
        return sseService.subscribe();
    }

    @PostMapping("/messages")
    public void sendMessage(@AuthenticationPrincipal UserDetailsImpl userDetails,
                            @Valid @RequestBody MessageDto messageDto) {
        var message = domainMapper.toDomain(messageDto);
        int id = messageRepository.save(message, userDetails.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
        sseService.sendEventToAll("messageReceived",
                new MessageNotificationDto(id, message.channelId()));
    }

    @GetMapping("/{channelId}/messages")
    public List<MessageDto> getMessages(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                        @PathVariable int channelId) {
        return messageRepository.findByChannelId(userDetails.getId(), channelId).stream().map(dtoMapper::toDto).toList();
    }

    @GetMapping
    public List<ChannelDto> getChannels(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                        @RequestParam(required = false) Boolean archived) {
        return messageRepository.findChannels(userDetails.getId(), archived);
    }

    @GetMapping("/{channelId}")
    public ChannelDto getChannel(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                 @PathVariable int channelId) {
        return messageRepository.findChannel(userDetails.getId(), channelId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/messages/{id}")
    public MessageDto getMessage(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                 @PathVariable int id) {
        return messageRepository.findById(userDetails.getId(), id).map(dtoMapper::toDto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public int createChannel(@AuthenticationPrincipal UserDetailsImpl userDetails,
                             @Valid @RequestBody CreateChannelDto channel) {
        return messageRepository.createChannel(userDetails.getId(), channel)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
    }

    @PostMapping("/topics")
    @ResponseStatus(HttpStatus.CREATED)
    public int createTopic(@AuthenticationPrincipal UserDetailsImpl userDetails,
                           @Valid @RequestBody ChatTopicDto topic) {
        return messageRepository.createTopic(userDetails.getId(), topic.name());
    }

    @GetMapping("/topics")
    public List<ChatTopicDto> getTopics(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        return messageRepository.findTopics(userDetails.getId());
    }

    @DeleteMapping("/topics/{topicId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTopic(@AuthenticationPrincipal UserDetailsImpl userDetails, @PathVariable int topicId) {
        if (!messageRepository.deleteTopic(userDetails.getId(), topicId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    @PutMapping("/topics/{topicId}/channels/{channelId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void attachChannel(@AuthenticationPrincipal UserDetailsImpl userDetails,
                              @PathVariable int topicId, @PathVariable int channelId) {
        if (!messageRepository.attachTopic(userDetails.getId(), topicId, channelId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/topics/{topicId}/channels/{channelId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void detachChannel(@AuthenticationPrincipal UserDetailsImpl userDetails,
                              @PathVariable int topicId, @PathVariable int channelId) {
        if (!messageRepository.detachTopic(userDetails.getId(), topicId, channelId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/topics/{topicId}/channels")
    public List<ChannelDto> getChannelsByTopic(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                               @PathVariable int topicId) {
        return messageRepository.findChannelsByTopic(userDetails.getId(), topicId);
    }

    @PatchMapping("/{channelId}/archived")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void setArchived(@AuthenticationPrincipal UserDetailsImpl userDetails,
                            @PathVariable int channelId, @RequestParam boolean archived) {
        if (!messageRepository.setPreferences(userDetails.getId(), channelId, archived, null)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    @PatchMapping("/{channelId}/pinned")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void setPinned(@AuthenticationPrincipal UserDetailsImpl userDetails,
                          @PathVariable int channelId, @RequestParam boolean pinned) {
        if (!messageRepository.setPreferences(userDetails.getId(), channelId, null, pinned)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }
}
