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
        select m.id, m.channel_id, m.priority, m.text, m.sent_time,
               concat_ws(' ', u.surname,u.name,u.middle_name) as author, u.role::text as role, u.profile_picture as avatar_url
        from messages m left join users u on u.id=m.sender_id
        where m.channel_id = ? order by m.sent_time,m.id
        """;
    private static final String SQL_FIND_CHANNELS = """
        select c.id, left(m.text, 20) as lastMessage, u.name, u.surname, u.middle_name as middleName, s.name as subject, c.title
        from channels c
        left join messages m on m.id = c.last_message_id
        join users u on u.id = c.teacher_id
        join subjects s on s.id = c.subject_id
        where group_id = ?
        """;
    private static final String SQL_FIND_CHANNEL_BY_ID = """
        select c.id, left(m.text, 20) as lastMessage, u.name, u.surname, u.middle_name as middleName, s.name as subject, c.title
        from channels c
        left join messages m on m.id = c.last_message_id
        join users u on u.id = c.teacher_id
        join subjects s on s.id = c.subject_id
        where c.id = ?
        """;
    private static final String SQL_SAVE = """
        insert into messages(channel_id,priority,text,sent_time,sender_id)
        select c.id, ?::priority, ?, current_timestamp, u.id
        from channels c join users u on u.id=?
        where c.id=? and ((u.role='TEACHER' and c.teacher_id=u.id)
            or (u.role='STUDENT_LEADER' and exists(select 1 from students s where s.id=u.id and s.group_id=c.group_id)))
        """;
    private static final String SQL_SAVE2 = """
        update channels
        set last_message_id = ?
        where id = ?
        """;
    private static final String SQL_FIND_BY_ID = """
            select m.id,m.channel_id,m.priority,m.text,m.sent_time,
                   concat_ws(' ',u.surname,u.name,u.middle_name) as author,u.role::text as role, u.profile_picture as avatar_url
            from messages m left join users u on u.id=m.sender_id where m.id=?
            """;
    public Optional<Message> findById(int id) {
        return jdbcClient.sql(SQL_FIND_BY_ID).param(id).query(Message.class).optional();
    }
    public List<Message> findByChannelId(int channelId) {
        return jdbcClient.sql(SQL_FIND_MESSAGES_BY_CHANNEL_ID).param(channelId).query(Message.class).list();
    }
    @org.springframework.transaction.annotation.Transactional
    public int save(Message message, int senderId) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        if (jdbcClient.sql(SQL_SAVE).params(message.priority() == null ? null : message.priority().name(),
                message.text().trim(), senderId, message.channelId()).update(keyHolder, "id") == 0) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN);
        }
        int messageId = keyHolder.getKey().intValue();
        jdbcClient.sql(SQL_SAVE2).params(messageId, message.channelId()).update();
        return messageId;
    }
    public List<ChannelDto> findChannels(int groupId) {
        return jdbcClient.sql(SQL_FIND_CHANNELS).param(groupId).query(ChannelDto.class).list();
    }
    public Optional<ChannelDto> findChannel(int id) {
        return jdbcClient.sql(SQL_FIND_CHANNEL_BY_ID).param(id).query(ChannelDto.class).optional();
    }
}
