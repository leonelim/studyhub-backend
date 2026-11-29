package ru.sdevo09.studyhub_backend.mapper;

import org.springframework.stereotype.Component;
import ru.sdevo09.studyhub_backend.dto.NoteDto;
import ru.sdevo09.studyhub_backend.dto.UserDto;
import ru.sdevo09.studyhub_backend.model.Note;
import ru.sdevo09.studyhub_backend.model.User;

@Component
public class DomainMapper {
    public User toDomain(UserDto userDto) {
        return new User(null, userDto.email(), userDto.password(), userDto.name(),
                userDto.surname(), userDto.middleName(), userDto.role(), userDto.profilePicture());
    }
    public Note toDomain(NoteDto noteDto) {
        return new Note(null, null, noteDto.title(), noteDto.content(),
                noteDto.emoji(), noteDto.priority(), noteDto.lesson_id());
    }
}
