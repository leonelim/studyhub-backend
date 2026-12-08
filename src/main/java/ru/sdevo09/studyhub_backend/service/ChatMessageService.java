package ru.sdevo09.studyhub_backend.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.dto.ChannelDto;
import ru.sdevo09.studyhub_backend.dto.MessageDto;
import ru.sdevo09.studyhub_backend.dto.MessageNotificationDto;
import ru.sdevo09.studyhub_backend.mapper.DomainMapper;
import ru.sdevo09.studyhub_backend.mapper.DtoMapper;
import ru.sdevo09.studyhub_backend.repository.MessageRepository;
import ru.sdevo09.studyhub_backend.repository.StudentRepository;

@Service
@RequiredArgsConstructor
public class ChatMessageService {
    private final SseService sseService;
    private final MessageRepository messageRepository;
    private final DtoMapper dtoMapper;
    private final DomainMapper domainMapper;
    private final StudentRepository studentRepository;

    public SseEmitter stream() {
        return sseService.subscribe();
    }

    public void sendMessage(UserDetailsImpl userDetails, MessageDto messageDto) {
        var message = domainMapper.toDomain(messageDto);
        if (message.text() == null || message.text().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        int id = messageRepository.save(message, userDetails.getId());
        sseService.sendEventToAll("messageReceived",
                new MessageNotificationDto(id, message.channelId()));
    }

    public List<MessageDto> getMessages(int channelId) {
        return messageRepository.findByChannelId(channelId).stream().map(dtoMapper::toDto).toList();
    }

    public List<ChannelDto> getChannels(UserDetailsImpl userDetails) {
        int id = userDetails.getId();
        int groupId = studentRepository.findGroupIdById(id);
        return messageRepository.findChannels(groupId);
    }

    public ChannelDto getChannel(int channelId) {
        return messageRepository.findChannel(channelId).get();
    }

    public MessageDto getMessage(int id) {
        return dtoMapper.toDto(messageRepository.findById(id).get());
    }
}
