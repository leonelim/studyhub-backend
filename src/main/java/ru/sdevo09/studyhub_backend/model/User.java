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
    private Integer id;
    private String email;
    private String password;
    private String name;
    private String surname;
    private String middleName;
    private Role role;
    public enum Role {
        STUDENT, TEACHER, GROUP_LEADER, ADMIN
    }
}
