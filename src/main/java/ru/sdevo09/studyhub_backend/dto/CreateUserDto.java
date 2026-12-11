package ru.sdevo09.studyhub_backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import ru.sdevo09.studyhub_backend.model.User;

import java.time.LocalDate;

public record CreateUserDto(@Email @NotBlank @Size(max = 100) String email,
                            @NotBlank @Size(min = 8, max = 255) String password,
                            @Size(max = 50) String name,
                            @Size(max = 50) String surname,
                            @Size(max = 50) String middleName,
                            @NotNull User.Role role,
                            LocalDate birthDate,
                            @Positive Integer groupId,
                            Integer startYear,
                            @Size(max = 50) String faculty) {}
