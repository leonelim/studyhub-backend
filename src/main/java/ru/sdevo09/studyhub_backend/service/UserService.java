package ru.sdevo09.studyhub_backend.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import ru.sdevo09.studyhub_backend.dto.UserDto;
import ru.sdevo09.studyhub_backend.exception.NotFoundException;
import ru.sdevo09.studyhub_backend.mapper.DtoMapper;
import ru.sdevo09.studyhub_backend.repository.UserRepository;

@Service
@AllArgsConstructor
public class UserService {
    private UserRepository userRepository;
    private final DtoMapper dtoMapper;

    public UserDto findUser(int id) {
        return userRepository.findById(id).map(dtoMapper::toDto)
                .orElseThrow(NotFoundException::new);
    }

    public void saveUser(UserDto userDto) {

    }
}
