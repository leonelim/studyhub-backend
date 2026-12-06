package ru.sdevo09.studyhub_backend.controller;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;

@RestController
@RequestMapping("/chat-topics")
@RequiredArgsConstructor
public class ChatTopicController {
    private final JdbcClient jdbc;

    public record Topic(UUID id, String name) {}

    @GetMapping
    public List<Topic> list(@AuthenticationPrincipal UserDetailsImpl user) {
        return jdbc.sql("select id, name from chat_topics where user_id = ? order by name, id")
                .param(user.getId()).query(Topic.class).list();
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void save(@AuthenticationPrincipal UserDetailsImpl user, @PathVariable UUID id, @RequestBody Topic topic) {
        if (!id.equals(topic.id()) || topic.name() == null || topic.name().isBlank() || topic.name().trim().length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid topic");
        }
        jdbc.sql("""
                insert into chat_topics(user_id, id, name) values (?, ?, ?)
                on conflict (user_id, id) do update set name = excluded.name
                """).params(user.getId(), id, topic.name().trim()).update();
    }

    public record Assignment(UUID topic, List<Integer> ids) {}
    public record Membership(int channelId, UUID topic) {}

    @GetMapping("/memberships")
    public List<Membership> memberships(@AuthenticationPrincipal UserDetailsImpl user) {
        return jdbc.sql("select channel_id,topic_id as topic from chat_topic_channels where user_id=?")
                .param(user.getId()).query(Membership.class).list();
    }

    @PutMapping("/memberships")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @org.springframework.transaction.annotation.Transactional
    public void assign(@AuthenticationPrincipal UserDetailsImpl user, @RequestBody Assignment assignment) {
        if (assignment.ids() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        for (int channel : assignment.ids()) {
            if (assignment.topic() == null) {
                jdbc.sql("delete from chat_topic_channels where channel_id=? and user_id=?").params(channel,user.getId()).update();
                continue;
            }
            int rows = jdbc.sql("""
                    insert into chat_topic_channels(user_id,channel_id,topic_id)
                    select t.user_id,c.id,t.id from chat_topics t join channels c on c.id=?
                    where t.user_id=? and t.id=? and (c.teacher_id=t.user_id or exists
                        (select 1 from students s where s.id=t.user_id and s.group_id=c.group_id))
                    on conflict (user_id,channel_id) do update set topic_id=excluded.topic_id, pinned=(chat_topic_channels.topic_id=excluded.topic_id and chat_topic_channels.pinned)
                    """).params(channel,user.getId(),assignment.topic()).update();
            if (rows == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal UserDetailsImpl user, @PathVariable UUID id) {
        jdbc.sql("delete from chat_topics where user_id = ? and id = ?").params(user.getId(), id).update();
    }
}
