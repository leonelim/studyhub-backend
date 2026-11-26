package ru.sdevo09.studyhub_backend.config;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import ru.sdevo09.studyhub_backend.model.User;

import java.util.Collection;
import java.util.List;

@NoArgsConstructor
public class UserDetailsImpl implements UserDetails {
    UserDetailsImpl(int id, String login,  String password) {
        this.id = id;
        this.login = login;
        this.password = password;
        this.authorities = List.of();
    }
    @Getter
    private int id;
    private String login;
    private String name;
    private String surname;
    private String middleName;
    private User.Role role;
    private String password;
    @Setter
    private List<GrantedAuthority> authorities;

    public UserDetailsImpl(int id, String login, String name,
                           String surname, String middleName, User.Role role, String password) {
        this.id = id;
        this.login = login;
        this.name = name;
        this.surname = surname;
        this.middleName = middleName;
        this.role = role;
        this.password = password;
        this.authorities = List.of();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public @Nullable String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return Long.toString(id);
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
