package ru.sdevo09.studyhub_backend.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;

@RestController
@RequiredArgsConstructor
@RequestMapping("/directory")
public class StudyDirectoryController {
    private final JdbcClient jdbc;
    public record Profile(String name,String surname,String middleName,String email,String profilePicture,
                          Integer course,String groupName,String faculty,String program,String studyForm,List<Performance> academicPerformance) {}
    public record Performance(String period,double score,int completed,List<String> disciplines) {}
    public record Member(String name,String birthDate,String role,String avatarUrl) {}
    public record GroupInfo(int id,String name) {}
    public record Change(String id,String lessonId,long changedAt,String summary) {}

    @GetMapping("/profile")
    public Profile profile(@AuthenticationPrincipal UserDetailsImpl user) {
        var performance = jdbc.sql("""
                select semester_start, round(avg(grade),2) as score, count(*) as completed,
                       array_agg(s.name order by s.name) as disciplines
                from academic_grades a join subjects s on s.id=a.subject_id
                where student_id=? group by semester_start order by semester_start
                """).param(user.getId()).query((rs,row) -> {
                    var start = rs.getDate("semester_start").toLocalDate();
                    String period = (start.getMonthValue() >= 7 ? "Осенний семестр " : "Весенний семестр ") + start.getYear();
                    return new Performance(period,rs.getDouble("score"),rs.getInt("completed"),
                            java.util.Arrays.asList((String[]) rs.getArray("disciplines").getArray()));
                }).list();
        return jdbc.sql("""
                select u.name,u.surname,u.middle_name,u.email,u.profile_picture,u.course,g.name as group_name,
                       g.faculty,g.program,g.study_form from users u left join students s on s.id=u.id
                left join groups g on g.id=s.group_id where u.id=?
                """).param(user.getId()).query((rs,row) -> new Profile(
                        rs.getString("name"),rs.getString("surname"),rs.getString("middle_name"),rs.getString("email"),
                        rs.getString("profile_picture"),rs.getObject("course",Integer.class),rs.getString("group_name"),
                        rs.getString("faculty"),rs.getString("program"),rs.getString("study_form"),performance)).single();
    }

    @GetMapping("/members")
    public List<Member> members(@AuthenticationPrincipal UserDetailsImpl user) {
        return jdbc.sql("""
                select concat_ws(' ',u.surname,u.name,u.middle_name) as name,u.birth_date::text as birth_date,u.role::text as role,u.profile_picture as avatar_url
                from students me join students s on me.group_id=s.group_id join users u on u.id=s.id
                where me.id=? order by u.surname,u.name,u.id
                """).param(user.getId()).query(Member.class).list();
    }

    /** Finds group names by a literal substring or an exact numeric ID. */
    @GetMapping("/groups")
    public List<String> searchGroups(@RequestParam String query) {
        String term = query.trim();
        if (term.isEmpty()) return List.of();
        return jdbc.sql("""
                select name from groups where strpos(lower(name), lower(?)) > 0 or id::text=?
                order by (lower(name)=lower(?) or id::text=?) desc, name, id limit 20
                """).params(term, term, term, term).query(String.class).list();
    }

    @GetMapping("/group")
    public GroupInfo group(@AuthenticationPrincipal UserDetailsImpl user,@RequestParam(required=false) String query) {
        var result = query == null ? jdbc.sql("select g.id,g.name from groups g join students s on s.group_id=g.id where s.id=?").param(user.getId())
                : jdbc.sql("select id,name from groups where lower(name)=lower(?) or id::text=? order by id limit 1").params(query.trim(),query.trim());
        return result.query(GroupInfo.class).optional().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/schedule-changes")
    public List<Change> changes(@AuthenticationPrincipal UserDetailsImpl user) {
        return jdbc.sql("""
                select c.id::text,c.lesson_id::text,(extract(epoch from c.changed_at)*1000)::bigint as changed_at,c.summary
                from schedule_changes c join students s on s.group_id=c.group_id where s.id=?
                and c.lesson_date between current_date and current_date+6
                and c.changed_at >= current_timestamp - interval '7 days' order by c.id
                """).param(user.getId()).query(Change.class).list();
    }
}
