package ru.sdevo09.studyhub_backend.service;

import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.dto.Channel;
import ru.sdevo09.studyhub_backend.dto.Pin;
import ru.sdevo09.studyhub_backend.dto.Update;
import ru.sdevo09.studyhub_backend.repository.ListPreferencesRepository;

@Service
@RequiredArgsConstructor
public class ListPreferencesService {
    private final ListPreferencesRepository repository;

    public List<Channel> channels(UserDetailsImpl user) {
        return repository.channels(user.getId());
    }

    @Transactional
    public void update(UserDetailsImpl user, Update change) {
        if (change.ids() == null || change.ids().isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        var allowed = channels(user).stream().map(Channel::id).collect(Collectors.toSet());
        if (!allowed.containsAll(change.ids())) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        for (int id : change.ids()) {
            if (change.scope() == null) {
                repository.updateChannel(user.getId(), id, change);
            } else {
                if (change.pinned() == null || change.archived() != null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
                if (repository.pinTopicChannel(user.getId(), id, change) == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
            }
        }
    }

    public List<Integer> pins(UserDetailsImpl user, Integer scope) {
        return repository.pins(user.getId(), scope);
    }

    public void pin(UserDetailsImpl user, int id, Pin pin) {
        if (repository.pin(user.getId(), id, pin) == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
}
