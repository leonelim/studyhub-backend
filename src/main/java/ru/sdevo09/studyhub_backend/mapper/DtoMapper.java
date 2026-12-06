package ru.sdevo09.studyhub_backend.mapper;

import org.springframework.stereotype.Component;
import ru.sdevo09.studyhub_backend.dto.*;
import ru.sdevo09.studyhub_backend.model.Message;
import ru.sdevo09.studyhub_backend.model.Note;
import ru.sdevo09.studyhub_backend.model.Topic;
import ru.sdevo09.studyhub_backend.model.User;

@Component
public class DtoMapper {
    public NoteDto toDto(Note note, NoteDto.LessonContext context) {
        return new NoteDto(note.getId(), note.getTitle(), note.getContent(),
                note.getEmoji(), note.getOwnerRole(), note.getLessonId(),
                note.getTopicId() == null ? null : new TopicDto(note.getTopicId(), note.getUserId(), null), context);
    }
    public NotePreviewDto toPreviewDto(Note note) {
        return new NotePreviewDto(note.getId(), note.getTitle(), note.getContent(),
                note.getEmoji(), note.getOwnerRole(), note.getLessonId(), note.getTopicId(), note.getUpdatedAt());
    }
    public UserDto toDto(User user) {
        return new UserDto(user.getId(), user.getEmail(), user.getPassword(),
                user.getName(), user.getSurname(), user.getMiddleName(),
                user.getRole(), user.getProfilePicture(), user.getCourse());
    }
    public MessageDto toDto(Message message) {
        return new MessageDto(message.id(), message.channelId(), message.priority(), message.text(), message.sentTime(), message.author(), message.role(), message.avatarUrl());
    }
    public TopicDto toDto(Topic topic) {
        return new TopicDto(topic.getId(), topic.getUserId(), topic.getTitle());
    }
}
