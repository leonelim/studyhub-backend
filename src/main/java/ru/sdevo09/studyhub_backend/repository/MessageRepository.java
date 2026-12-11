package ru.sdevo09.studyhub_backend.repository;

import lombok.AllArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import ru.sdevo09.studyhub_backend.dto.ChannelDto;
import ru.sdevo09.studyhub_backend.model.Message;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@AllArgsConstructor
public class MessageRepository {
    private JdbcClient jdbcClient;
    private static final String SQL_FIND_MESSAGES_BY_CHANNEL_ID = """
        select message_id as id, channel_id, priority, text, sent_time
        from messages
        where channel_id = ?
        """;
    private static final String SQL_FIND_CHANNELS = """
        select c.channel_id as id, (select left(text, 20) from messages where channel_id = c.channel_id order by message_id desc limit 1) as lastMessage, u.name, u.surname, u.middle_name as middleName, s.name as subject, c.title
        from channels c
        join users u on u.user_id = c.teacher_id
        join subjects s on s.subject_id = c.subject_id
        where group_id = ?
        """;
    private static final String SQL_FIND_CHANNEL_BY_ID = """
        select c.channel_id as id, (select left(text, 20) from messages where channel_id = c.channel_id order by message_id desc limit 1) as lastMessage, u.name, u.surname, u.middle_name as middleName, s.name as subject, c.title
        from channels c
        join users u on u.user_id = c.teacher_id
        join subjects s on s.subject_id = c.subject_id
        where channel_id = ?
        """;
    private static final String SQL_SAVE = """
        insert into messages values
        (default, ?, ?::priority, ?, ?, ?)
        """;
    private static final String SQL_FIND_BY_ID = """
            select message_id as id, channel_id, text, priority, sent_time
            from messages
            where message_id = ?
            """;
    public Optional<Message> findById(int id) {
        return jdbcClient.sql(SQL_FIND_BY_ID).param(id).query(Message.class).optional();
    }
    public List<Message> findByChannelId(int channelId) {
        return jdbcClient.sql(SQL_FIND_MESSAGES_BY_CHANNEL_ID).param(channelId).query(Message.class).list();
    }
    public int save(Message message, Integer userId) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcClient.sql(SQL_SAVE).params(message.channelId(), message.priority().toString(), message.text(), LocalDateTime.now(), userId).update(keyHolder, "message_id");
        int messageId = keyHolder.getKey().intValue();
        return messageId;
    }
    public List<ChannelDto> findChannels(int groupId) {
        return jdbcClient.sql(SQL_FIND_CHANNELS).param(groupId).query(ChannelDto.class).list();
    }
    public Optional<ChannelDto> findChannel(int id) {
        return jdbcClient.sql(SQL_FIND_CHANNEL_BY_ID).param(id).query(ChannelDto.class).optional();
    }
}
