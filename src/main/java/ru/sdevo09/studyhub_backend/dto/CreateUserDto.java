package ru.sdevo09.studyhub_backend.dto;

import ru.sdevo09.studyhub_backend.model.User;

public record CreateUserDto(int id, String login, String password, String name, String surname, String middleName,
                            User.Role role) {
}
