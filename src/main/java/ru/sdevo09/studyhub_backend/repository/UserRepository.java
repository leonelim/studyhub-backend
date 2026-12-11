package ru.sdevo09.studyhub_backend.repository;

import lombok.AllArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Repository;
import ru.sdevo09.studyhub_backend.model.User;

import java.util.List;
import java.util.Optional;

@AllArgsConstructor
@Repository
public class UserRepository {
    private final JdbcClient jdbcClient;
    private final PasswordEncoder passwordEncoder;
    private static final String SQL_FIND_BY_EMAIL_SECURITY = """
            select user_id as id, email, password, role
            from users
            where email = ?
            """;
    private static final String SQL_FIND_BY_EMAIL = """
            select user_id as id, email, name, surname, middle_name as middleName,
                role, profile_picture as profilePicture
            from users
            where email = ?
            """;
    private static final String SQL_FIND_BY_ID= """
            select user_id as id, email, name, surname, middle_name as middleName,
                role, profile_picture as profilePicture
            from users
            where user_id = ?
            """;
    private static final String SQL_SAVE_USER = """
            insert into users
            values (?, ?, ?, ?, ?, ?, ?::user_role)
            """;
    private static final String SQL_CHANGE_PASSWORD = """
            update users
            set password = ?
            where id = ?
            """;
    private static final String SQL_SAVE_PROFILE_PICTURE_URL = """
            update users
            set profile_picture = ?
            where user_id = ?
            """;

    public void saveProfilePictureUrl(int id, String url) {
        jdbcClient.sql(SQL_SAVE_PROFILE_PICTURE_URL).params(url, id).update();
    }
    public Optional<User> findByEmailSecurity(String email) {
        return jdbcClient.sql(SQL_FIND_BY_EMAIL_SECURITY).param(email).query(User.class).optional();
    }
    public Optional<User> findByEmail(String email) {
        return jdbcClient.sql(SQL_FIND_BY_EMAIL).param(email).query(User.class).optional();
    }
    public Optional<User> findById(int id) {
        return jdbcClient.sql(SQL_FIND_BY_ID).param(id).query(User.class).optional();
    }
    public void saveUser(User user) {
        String encodedPass = passwordEncoder.encode(user.getPassword());
        jdbcClient.sql(SQL_SAVE_USER).param(user.getId()).param(user.getEmail()).param(encodedPass)
                .param(user.getName()).param(user.getSurname()).param(user.getMiddleName())
                .param(user.getRole().toString())
                .update();
    }
    public void changePassword(long id, String password) {
        String encodedPass = passwordEncoder.encode(password);
        jdbcClient.sql(SQL_CHANGE_PASSWORD).param(encodedPass).param(id).update();
    }
}
