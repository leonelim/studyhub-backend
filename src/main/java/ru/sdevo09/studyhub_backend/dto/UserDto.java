package ru.sdevo09.studyhub_backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import ru.sdevo09.studyhub_backend.model.User;

import java.time.LocalDate;

public record UserDto(Integer id,
                      @Email
                      @NotBlank
                      String email,
                      @Size(min = 8) String password,
                      @Size(max = 50) String name,
                      @Size(max = 50) String surname,
                      @Size(max = 50) String middleName,
                      User.Role role,
                      String profilePicture,
                      LocalDate birthday) {}
