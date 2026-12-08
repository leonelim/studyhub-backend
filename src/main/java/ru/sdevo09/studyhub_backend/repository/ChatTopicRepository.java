package ru.sdevo09.studyhub_backend.repository;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import ru.sdevo09.studyhub_backend.dto.Membership;
import ru.sdevo09.studyhub_backend.dto.Topic;

@Repository
@RequiredArgsConstructor
public class ChatTopicRepository {
    private final JdbcClient jdbc;

    public List<Topic> list(int userId) {
        return jdbc.sql("select id, name from user_chat_topics where user_id = ? order by name, id")
                .param(userId).query(Topic.class).list();
    }

    public void save(int userId, UUID id, String name) {
        jdbc.sql("call save_chat_topic(?, ?, ?)").params(userId, id, name).update();
    }

    public List<Membership> memberships(int userId) {
        return jdbc.sql("select channel_id, topic_id as topic from chat_topic_channels where user_id = ?")
                .param(userId).query(Membership.class).list();
    }

    public void unassign(int userId, int channel) {
        jdbc.sql("delete from chat_topic_channels where channel_id = ? and user_id = ?").params(channel, userId).update();
    }

    public int assign(int userId, int channel, UUID topic) {
        return jdbc.sql("""
                    insert into chat_topic_channels(user_id,channel_id,topic_id)
                    select t.user_id,c.id,t.id from chat_topics t join channels c on c.id=?
                    where t.user_id=? and t.id=? and (c.teacher_id=t.user_id or exists
                        (select 1 from students s where s.id=t.user_id and s.group_id=c.group_id))
                    on conflict (user_id,channel_id) do update set topic_id=excluded.topic_id, pinned=(chat_topic_channels.topic_id=excluded.topic_id and chat_topic_channels.pinned)
                    """).params(channel,userId,topic).update();
    }

    public void delete(int userId, UUID id) {
        jdbc.sql("delete from user_chat_topics where user_id = ? and id = ?").params(userId, id).update();
    }
}
