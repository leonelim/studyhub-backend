package ru.sdevo09.studyhub_backend.repository;

import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import ru.sdevo09.studyhub_backend.dto.Change;
import ru.sdevo09.studyhub_backend.dto.GroupInfo;
import ru.sdevo09.studyhub_backend.dto.Member;
import ru.sdevo09.studyhub_backend.dto.Performance;
import ru.sdevo09.studyhub_backend.dto.Profile;

@Repository
@RequiredArgsConstructor
public class StudyDirectoryRepository {
    private final JdbcClient jdbc;

    public List<Performance> performance(int userId) {
        return jdbc.sql("select * from student_performance(?) order by semester_start")
                .param(userId).query((rs, row) -> new Performance(rs.getString("period"),
                        rs.getDouble("score"), rs.getInt("completed"),
                        java.util.Arrays.asList((String[]) rs.getArray("disciplines").getArray()))).list();
    }

    public Profile profile(int userId, List<Performance> performance) {
        return jdbc.sql("select * from directory_profiles where id = ?")
                .param(userId).query((rs,row) -> new Profile(
                        rs.getString("name"),rs.getString("surname"),rs.getString("middle_name"),rs.getString("email"),
                        rs.getString("profile_picture"),rs.getObject("course",Integer.class),rs.getString("group_name"),
                        rs.getString("faculty"),rs.getString("program"),rs.getString("study_form"),performance)).single();
    }

    public List<Member> members(int userId) {
        return jdbc.sql("""
                select name, birth_date, role, avatar_url from directory_members
                where group_id = (select group_id from students where id = ?)
                order by surname, given_name, id
                """).param(userId).query(Member.class).list();
    }

    public List<String> searchGroups(String term) {
        return jdbc.sql("select name from search_study_groups(?) order by exact_match desc, name, id")
                .param(term).query(String.class).list();
    }

    public Optional<GroupInfo> ownGroup(int userId) {
        return jdbc.sql("select g.id, g.name from groups g join students s on s.group_id = g.id where s.id = ?")
                .param(userId).query(GroupInfo.class).optional();
    }

    public Optional<GroupInfo> namedGroup(String term) {
        return jdbc.sql("select id, name from groups where lower(name) = lower(?) or id::text = ? order by id limit 1")
                .params(term, term).query(GroupInfo.class).optional();
    }

    public List<Change> changes(int userId) {
        return jdbc.sql("""
                select c.id::text,c.lesson_id::text,(extract(epoch from c.changed_at)*1000)::bigint as changed_at,c.summary
                from schedule_changes c join students s on s.group_id=c.group_id where s.id=?
                and c.lesson_date between current_date and current_date+6
                and c.changed_at >= current_timestamp - interval '7 days' order by c.id
                """).param(userId).query(Change.class).list();
    }
}
