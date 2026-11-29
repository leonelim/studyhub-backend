package ru.sdevo09.studyhub_backend.mapper;

import org.springframework.stereotype.Component;
import ru.sdevo09.studyhub_backend.dto.NoteDto;
import ru.sdevo09.studyhub_backend.dto.NotePreviewDto;
import ru.sdevo09.studyhub_backend.dto.UserDto;
import ru.sdevo09.studyhub_backend.model.Note;
import ru.sdevo09.studyhub_backend.model.User;

@Component
public class DtoMapper {
    public NoteDto toDto(Note note) {
        return new NoteDto(note.getId(), note.getTitle(), note.getContent(),
                note.getEmoji(), note.getPriority(), note.getLessonId());
    }
    public NotePreviewDto toPreviewDto(Note note) {
        return new NotePreviewDto(note.getTitle(), note.getContent(),
                note.getEmoji(), note.getPriority());
    }
    public UserDto toDto(User user) {
        return new UserDto(user.getId(), user.getEmail(), user.getPassword(),
                user.getName(), user.getSurname(), user.getMiddleName(),
                user.getRole(), user.getPicture());
    }
}
