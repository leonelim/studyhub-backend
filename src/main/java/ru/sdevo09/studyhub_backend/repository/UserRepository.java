package ru.sdevo09.studyhub_backend.repository;

import lombok.AllArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Repository;
import ru.sdevo09.studyhub_backend.dto.CreateUserDto;
import ru.sdevo09.studyhub_backend.dto.GroupMemberDto;
import ru.sdevo09.studyhub_backend.dto.ProfileDto;
import ru.sdevo09.studyhub_backend.dto.UserDto;
import ru.sdevo09.studyhub_backend.model.User;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@AllArgsConstructor
@Repository
public class UserRepository {
    private final JdbcClient jdbcClient;
    private final PasswordEncoder passwordEncoder;

    public void saveProfilePictureUrl(int id, String url) {
        jdbcClient.sql("call set_profile_picture(?, ?)").params(id, url).update();
    }

    public Optional<User> findByEmailSecurity(String email) {
        return jdbcClient.sql("select * from auth_user(?)").param(email).query(User.class).optional();
    }

    public Optional<User> findById(int id) {
        return jdbcClient.sql("select * from profile(?)").param(id).query(User.class).optional();
    }

    public int createUser(CreateUserDto user) {
        String encodedPassword = passwordEncoder.encode(user.password());
        return jdbcClient.sql("call create_user(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, null)")
                .params(user.email(), encodedPassword, user.name(), user.surname(), user.middleName(),
                        user.role().name(), user.birthDate(), user.groupId(), user.startYear(), user.faculty())
                .query(Integer.class).single();
    }

    public Optional<ProfileDto> findProfile(int id) {
        var profile = jdbcClient.sql("select * from profile(?)").param(id).query((rs, rowNum) -> {
            var user = new UserDto(rs.getInt("id"), rs.getString("email"), null, rs.getString("name"),
                    rs.getString("surname"), rs.getString("middle_name"),
                    User.Role.valueOf(rs.getString("role")), rs.getString("profile_picture"));
            return new ProfileDto(user, rs.getObject("birth_date", LocalDate.class),
                    rs.getObject("group_id", Integer.class), rs.getString("group_name"),
                    rs.getString("study_form"), rs.getString("faculty"), rs.getBigDecimal("average_grade"), List.of());
        }).optional();
        return profile.map(data -> new ProfileDto(data.user(), data.birthDate(), data.groupId(), data.groupName(),
                data.studyForm(), data.faculty(), data.averageGrade(),
                data.groupId() == null ? List.of() : jdbcClient.sql("select * from profile_group_members(?)")
                        .param(data.groupId()).query(GroupMemberDto.class).list()));
    }
}
