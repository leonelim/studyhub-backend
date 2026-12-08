package ru.sdevo09.studyhub_backend.repository;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import ru.sdevo09.studyhub_backend.dto.Channel;
import ru.sdevo09.studyhub_backend.dto.Pin;
import ru.sdevo09.studyhub_backend.dto.Update;

@Repository
@RequiredArgsConstructor
public class ListPreferencesRepository {
    private final JdbcClient jdbc;

    public List<Channel> channels(int userId) {
        return jdbc.sql("""
                select c.id, coalesce(p.archived,false) archived, coalesce(p.pinned,false) pinned,
                       coalesce(t.pinned,false) topic_pinned from channels c
                left join channel_preferences p on p.channel_id=c.id and p.user_id=?
                left join chat_topic_channels t on t.channel_id=c.id and t.user_id=?
                where c.teacher_id=? or exists(select 1 from students s where s.id=? and s.group_id=c.group_id)
                """).params(userId,userId,userId,userId).query(Channel.class).list();
    }

    public int pinTopicChannel(int userId, int id, Update change) {
        return jdbc.sql("update chat_topic_channels set pinned=? where channel_id=? and user_id=? and topic_id=?")
                .params(change.pinned(), id, userId, change.scope()).update();
    }

    public void updateChannel(int userId, int id, Update change) {
        jdbc.sql("""
                    insert into channel_preferences(user_id,channel_id,archived,pinned)
                    values (:uid,:id,coalesce(:archive,false),coalesce(:pin,false))
                    on conflict(user_id,channel_id) do update set archived=coalesce(:archive,channel_preferences.archived),
                        pinned=coalesce(:pin,channel_preferences.pinned)
                    """).param("uid",userId).param("id",id).param("archive",change.archived()).param("pin",change.pinned()).update();
    }

    public List<Integer> pins(int userId, Integer scope) {
        return (scope==null ? jdbc.sql("select id from notes where user_id=? and pinned").param(userId)
            : jdbc.sql("select id from notes where user_id=? and topic_id=? and topic_pinned").params(userId,scope)).query(Integer.class).list();
    }

    public int pin(int userId, int id, Pin pin) {
        return (pin.scope()==null ? jdbc.sql("update notes set pinned=? where id=? and user_id=?").params(pin.pinned(),id,userId)
            : jdbc.sql("update notes set topic_pinned=? where id=? and user_id=? and topic_id=?").params(pin.pinned(),id,userId,pin.scope())).update();
    }
}
