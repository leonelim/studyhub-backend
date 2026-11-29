package ru.sdevo09.studyhub_backend.service;

import lombok.AllArgsConstructor;
import ru.sdevo09.studyhub_backend.dto.UserDto;
import ru.sdevo09.studyhub_backend.repository.UserRepository;

@AllArgsConstructor
public class UserService {
    private UserRepository userRepository;
    public void saveUser(UserDto userDto) {

    }
}
