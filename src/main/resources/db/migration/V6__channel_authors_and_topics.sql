ALTER TABLE messages ADD COLUMN sender_id integer REFERENCES users(id);
UPDATE messages m SET sender_id = c.teacher_id FROM channels c WHERE m.channel_id = c.id;

CREATE TABLE chat_topic_channels (
    user_id integer NOT NULL,
    channel_id integer NOT NULL REFERENCES channels(id) ON DELETE CASCADE,
    topic_id uuid NOT NULL,
    PRIMARY KEY (user_id, channel_id),
    FOREIGN KEY (user_id, topic_id) REFERENCES chat_topics(user_id, id) ON DELETE CASCADE
);
