package ru.sdevo09.studyhub_backend.repository;

import lombok.AllArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import ru.sdevo09.studyhub_backend.dto.ChannelDto;
import ru.sdevo09.studyhub_backend.model.Channel;
import ru.sdevo09.studyhub_backend.model.Message;

import java.time.LocalDateTime;
import java.util.List;

@Repository
@AllArgsConstructor
public class MessageRepository {
    private JdbcClient jdbcClient;
    private static final String SQL_FIND_MESSAGES_BY_CHANNEL_ID = """
        select id, channel_id as channelId, priority, text, sent_time as sentTime
        from messages
        where channel_id = ?
        """;
    private static final String SQL_FIND_CHANNELS = """
        select c.id, left(m.text, 20) as lastMessage, u.name, u.surname, u.middle_name as middleName, s.name as subject, c.title
        from channels c
        left join messages m on m.id = c.last_message_id
        join users u on u.id = c.teacher_id
        join subjects s on s.id = c.subject_id
        where group_id = ?
        """;
    private static final String SQL_SAVE = """
        insert into messages values
        (default, ?, 'LOW', ?, ?)
        """;
    private static final String SQL_SAVE2 = """
        update channels
        set last_message_id = ?
        where id = ?
        """;
    public List<Message> findByChannelId(int channelId) {
        return jdbcClient.sql(SQL_FIND_MESSAGES_BY_CHANNEL_ID).param(channelId).query(Message.class).list();
    }
    public void save(Message message) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcClient.sql(SQL_SAVE).params(message.channelId(), message.text(), LocalDateTime.now()).update(keyHolder, "id");
        jdbcClient.sql(SQL_SAVE2).params(keyHolder.getKey(), message.channelId()).update();
    }
    public List<ChannelDto> findChannels(int groupId) {
        return jdbcClient.sql(SQL_FIND_CHANNELS).param(groupId).query(ChannelDto.class).list();
    }
}
