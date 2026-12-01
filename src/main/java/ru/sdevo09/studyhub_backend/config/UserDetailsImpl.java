package ru.sdevo09.studyhub_backend.config;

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
    UserDetailsImpl(int id, String email, String password, User.Role role) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.authorities = List.of();
        this.role = role;
    }
    @Getter
    private int id;
    private String email;
    private String password;
    @Getter
    private User.Role role;
    @Setter
    private List<GrantedAuthority> authorities;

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
        return email;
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
