package ru.sdevo09.studyhub_backend.config;

import lombok.AllArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import ru.sdevo09.studyhub_backend.model.User;
import ru.sdevo09.studyhub_backend.repository.UserRepository;

import java.util.List;

@Service
@AllArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {
    private UserRepository userRepository;
    @Override
    @NullMarked
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmailSecurity(email).orElseThrow(() -> new UsernameNotFoundException("User not found"));
        var userDetails = new UserDetailsImpl(user.getId(), user.getEmail(), user.getPassword(), user.getRole());
        if (user.getRole() == User.Role.ADMIN) {
            SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_ADMIN");
            userDetails.setAuthorities(List.of(authority));
        }
        return userDetails;
    }
}
