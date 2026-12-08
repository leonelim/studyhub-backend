package ru.sdevo09.studyhub_backend.service;

import java.util.HashSet;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.dto.Block;
import ru.sdevo09.studyhub_backend.dto.Entry;
import ru.sdevo09.studyhub_backend.dto.TopicAssignment;
import ru.sdevo09.studyhub_backend.dto.TopicName;
import ru.sdevo09.studyhub_backend.repository.NotebookRepository;

@Service
@RequiredArgsConstructor
public class NotebookService {
    private final NotebookRepository repository;

    @Transactional
    public int create(UserDetailsImpl user, Entry entry) {
        validate(user, entry);
        int id = repository.create(user.getId(), user.getRole().name(), entry);
        repository.writeBlocks(id, entry.blocks());
        return id;
    }

    @Transactional
    public void update(UserDetailsImpl user, int id, Entry entry) {
        validate(user, entry);
        requireChanged(repository.update(user.getId(), id, entry));
        repository.writeBlocks(id, entry.blocks());
    }

    public void linkLesson(UserDetailsImpl user, int id, Integer lessonId) {
        requireChanged(repository.linkLesson(user.getId(), id, lessonId));
    }

    public void delete(UserDetailsImpl user, int id) {
        requireChanged(repository.delete(user.getId(), id));
    }

    public List<Block> blocks(UserDetailsImpl user, int id) {
        return repository.blocks(user.getId(), id);
    }

    public void rename(UserDetailsImpl user, int id, TopicName topic) {
        if (topic.name() == null || topic.name().isBlank() || topic.name().trim().length() > 255)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        requireChanged(repository.rename(user.getId(), id, topic.name().trim()));
    }

    public void deleteTopic(UserDetailsImpl user, int id) {
        requireChanged(repository.deleteTopic(user.getId(), id));
    }

    @Transactional
    public void assign(UserDetailsImpl user, TopicAssignment assignment) {
        if (assignment.note_ids()==null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        for (int id : assignment.note_ids()) {
            requireChanged(repository.assign(user.getId(), id, assignment.topic_id()));
        }
    }

    private void validate(UserDetailsImpl user, Entry entry) {
        if (entry.title() == null || entry.title().isBlank() || entry.blocks() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        var ids = new HashSet<String>();
        for (Block block : entry.blocks()) {
            if (block == null || block.id() == null || block.id().isBlank() || !ids.add(block.id()) || block.text() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            }
        }
        if (entry.topic_id() != null && !repository.ownsTopic(user.getId(), entry.topic_id())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
    }

    private void requireChanged(int rows) {
        if (rows == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
}
