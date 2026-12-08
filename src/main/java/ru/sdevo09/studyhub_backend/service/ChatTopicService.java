package ru.sdevo09.studyhub_backend.service;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.dto.Assignment;
import ru.sdevo09.studyhub_backend.dto.Membership;
import ru.sdevo09.studyhub_backend.dto.Topic;
import ru.sdevo09.studyhub_backend.repository.ChatTopicRepository;

@Service
@RequiredArgsConstructor
public class ChatTopicService {
    private final ChatTopicRepository repository;

    public List<Topic> list(UserDetailsImpl user) {
        return repository.list(user.getId());
    }

    public void save(UserDetailsImpl user, UUID id, Topic topic) {
        if (!id.equals(topic.id()) || topic.name() == null || topic.name().isBlank() || topic.name().trim().length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid topic");
        }
        repository.save(user.getId(), id, topic.name().trim());
    }

    public List<Membership> memberships(UserDetailsImpl user) {
        return repository.memberships(user.getId());
    }

    @Transactional
    public void assign(UserDetailsImpl user, Assignment assignment) {
        if (assignment.ids() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        for (int channel : assignment.ids()) {
            if (assignment.topic() == null) {
                repository.unassign(user.getId(), channel);
            } else if (repository.assign(user.getId(), channel, assignment.topic()) == 0) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND);
            }
        }
    }

    public void delete(UserDetailsImpl user, UUID id) {
        repository.delete(user.getId(), id);
    }
}
