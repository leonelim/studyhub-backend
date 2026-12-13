package ru.sdevo09.studyhub_backend.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.net.URI;
import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class User {
    private Integer id;
    private String email;
    private String password;
    private String name;
    private String surname;
    private String middleName;
    private Role role;
    private String profilePicture;
    public enum Role {
        STUDENT, TEACHER, STUDENT_LEADER, ADMIN
    }
    private LocalDate birthdate;
}
