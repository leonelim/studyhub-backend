package ru.sdevo09.studyhub_backend.mapper;

import org.springframework.stereotype.Component;
import ru.sdevo09.studyhub_backend.dto.MessageDto;
import ru.sdevo09.studyhub_backend.dto.NoteDto;
import ru.sdevo09.studyhub_backend.dto.TopicDto;
import ru.sdevo09.studyhub_backend.dto.UserDto;
import ru.sdevo09.studyhub_backend.model.Message;
import ru.sdevo09.studyhub_backend.model.Note;
import ru.sdevo09.studyhub_backend.model.Topic;
import ru.sdevo09.studyhub_backend.model.User;

@Component
public class DomainMapper {
    public User toDomain(UserDto userDto) {
        return new User(null, userDto.email(), userDto.password(), userDto.name(),
                userDto.surname(), userDto.middleName(), userDto.role(), userDto.profilePicture(), userDto.course());
    }
    public Note toDomain(NoteDto noteDto) {
        return new Note(null, null, noteDto.title(), noteDto.content(),
                noteDto.emoji(), noteDto.ownerRole(), noteDto.lesson_id(), noteDto.topicDto() == null ? null : noteDto.topicDto().id(), null);
    }
    public Message toDomain(MessageDto messageDto) {
        return new Message(messageDto.id(), messageDto.channelId(), messageDto.priority(),
                messageDto.text(), messageDto.sentTime(), null, null, null);
    }
    public Topic toDomain(TopicDto topicDto) {
        return new Topic(topicDto.id(), topicDto.userId(), topicDto.title());
    }
}
