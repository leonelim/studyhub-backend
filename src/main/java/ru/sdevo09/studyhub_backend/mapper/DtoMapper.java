package ru.sdevo09.studyhub_backend.mapper;

import org.springframework.stereotype.Component;
import ru.sdevo09.studyhub_backend.dto.*;
import ru.sdevo09.studyhub_backend.model.Message;
import ru.sdevo09.studyhub_backend.model.Note;
import ru.sdevo09.studyhub_backend.model.Topic;
import ru.sdevo09.studyhub_backend.model.User;

@Component
public class DtoMapper {
    public NoteDto toDto(Note note) {
        return new NoteDto(note.getId(), note.getTitle(), note.getText(),
                note.getEmoji(), note.getLessonId(), note.getTopicId(), note.isPinned(), note.isTopicPinned());
    }
    public NotePreviewDto toPreviewDto(Note note) {
        return new NotePreviewDto(note.getId(), note.getTitle(), note.getText(),
                note.getEmoji(), note.isPinned(), note.isTopicPinned());
    }
    public UserDto toDto(User user) {
        return new UserDto(user.getId(), user.getEmail(), user.getPassword(),
                user.getName(), user.getSurname(), user.getMiddleName(),
                user.getRole(), user.getProfilePicture(), user.getBirthdate());
    }
    public MessageDto toDto(Message message) {
        return new MessageDto(message.id(), message.channelId(), message.priority(), message.text(), message.sentTime());
    }
    public TopicDto toDto(Topic topic) {
        return new TopicDto(topic.getId(), topic.getUserId(), topic.getTitle());
    }
}
