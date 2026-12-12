package ru.sdevo09.studyhub_backend.repository;

import lombok.AllArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import ru.sdevo09.studyhub_backend.dto.ChannelDto;
import ru.sdevo09.studyhub_backend.dto.ChatTopicDto;
import ru.sdevo09.studyhub_backend.dto.CreateChannelDto;
import ru.sdevo09.studyhub_backend.model.Message;

import java.util.List;
import java.util.Optional;

@Repository
@AllArgsConstructor
public class MessageRepository {
    private JdbcClient jdbcClient;

    public Optional<Message> findById(int userId, int id) {
        return jdbcClient.sql("select * from channel_messages(?, null, ?)").params(userId, id)
                .query(Message.class).optional();
    }

    public List<Message> findByChannelId(int userId, int channelId) {
        return jdbcClient.sql("select * from channel_messages(?, ?)").params(userId, channelId)
                .query(Message.class).list();
    }

    public Optional<Integer> save(Message message, int userId) {
        return jdbcClient.sql("select send_channel_message(?, ?, ?, ?)")
                .params(userId, message.channelId(), message.priority().name(), message.text())
                .query(Integer.class).optional();
    }

    public List<ChannelDto> findChannels(int userId, Boolean archived) {
        if (archived != null) {
            return jdbcClient.sql("select * from channels_by_archive(?, ?)").params(userId, archived)
                    .query(ChannelDto.class).list();
        }
        return jdbcClient.sql("select * from channels_for_user(?)").param(userId).query(ChannelDto.class).list();
    }

    public Optional<ChannelDto> findChannel(int userId, int channelId) {
        return jdbcClient.sql("select * from channels_for_user(?, ?)").params(userId, channelId)
                .query(ChannelDto.class).optional();
    }

    public List<ChannelDto> findChannelsByTopic(int userId, int topicId) {
        return jdbcClient.sql("select * from channels_for_user(?, null, ?)").params(userId, topicId)
                .query(ChannelDto.class).list();
    }

    public Optional<Integer> createChannel(int userId, CreateChannelDto channel) {
        return jdbcClient.sql("select create_channel(?, ?, ?, ?)")
                .params(userId, channel.groupId(), channel.subjectId(), channel.title()).query(Integer.class).optional();
    }

    public int createTopic(int userId, String name) {
        return jdbcClient.sql("select create_chat_topic(?, ?)").params(userId, name).query(Integer.class).single();
    }

    public List<ChatTopicDto> findTopics(int userId) {
        return jdbcClient.sql("select * from chat_topics_for_user(?)").param(userId).query(ChatTopicDto.class).list();
    }

    public boolean deleteTopic(int userId, int topicId) {
        return jdbcClient.sql("select delete_chat_topic(?, ?)").params(userId, topicId).query(Boolean.class).single();
    }

    public boolean attachTopic(int userId, int topicId, int channelId) {
        return jdbcClient.sql("select attach_channel_topic(?, ?, ?)").params(userId, topicId, channelId)
                .query(Boolean.class).single();
    }

    public boolean detachTopic(int userId, int topicId, int channelId) {
        return jdbcClient.sql("select detach_channel_topic(?, ?, ?)").params(userId, topicId, channelId)
                .query(Boolean.class).single();
    }

    public boolean setPreferences(int userId, int channelId, Boolean archived, Boolean pinned) {
        return jdbcClient.sql("select set_channel_preference(?, ?, ?, ?)").params(userId, channelId, archived, pinned)
                .query(Boolean.class).single();
    }
}
