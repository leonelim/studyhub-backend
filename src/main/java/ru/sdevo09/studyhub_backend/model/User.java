package ru.sdevo09.studyhub_backend.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class User {
    private int id;
    private String login;
    private String name;
    private String surname;
    private String middleName;
    private String password;
    private Role role;
    public enum Role {
        STUDENT, TEACHER, GROUP_LEADER, ADMIN
    }
}
