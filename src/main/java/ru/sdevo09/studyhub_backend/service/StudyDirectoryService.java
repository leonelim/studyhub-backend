package ru.sdevo09.studyhub_backend.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;
import ru.sdevo09.studyhub_backend.dto.Change;
import ru.sdevo09.studyhub_backend.dto.GroupInfo;
import ru.sdevo09.studyhub_backend.dto.Member;
import ru.sdevo09.studyhub_backend.dto.Profile;
import ru.sdevo09.studyhub_backend.repository.StudyDirectoryRepository;

@Service
@RequiredArgsConstructor
public class StudyDirectoryService {
    private final StudyDirectoryRepository repository;

    public Profile profile(UserDetailsImpl user) {
        return repository.profile(user.getId(), repository.performance(user.getId()));
    }

    public List<Member> members(UserDetailsImpl user) {
        return repository.members(user.getId());
    }

    public List<String> searchGroups(String query) {
        String term = query.trim();
        return term.isEmpty() ? List.of() : repository.searchGroups(term);
    }

    public GroupInfo group(UserDetailsImpl user, String query) {
        return (query == null ? repository.ownGroup(user.getId()) : repository.namedGroup(query.trim()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public List<Change> changes(UserDetailsImpl user) {
        return repository.changes(user.getId());
    }
}
