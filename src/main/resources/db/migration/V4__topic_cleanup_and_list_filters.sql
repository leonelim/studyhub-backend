CREATE OR REPLACE FUNCTION maintain_note() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    NEW.updated_at := current_timestamp;
    IF TG_OP = 'INSERT' AND NEW.topic_id IS NULL THEN
        NEW.topic_pinned := false;
    END IF;
    RETURN NEW;
END;
$$;

CREATE FUNCTION clear_note_topic_pin() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    UPDATE notes SET topic_pinned = false WHERE note_id = NEW.note_id;
    RETURN NULL;
END;
$$;

-- ON DELETE SET NULL also fires this trigger when a note topic is deleted.
CREATE TRIGGER note_topic_changed AFTER UPDATE OF topic_id ON notes
FOR EACH ROW
WHEN (OLD.topic_id IS DISTINCT FROM NEW.topic_id AND NEW.topic_pinned)
EXECUTE FUNCTION clear_note_topic_pin();

CREATE VIEW user_note_topics AS
SELECT note_topic_id, user_id, title FROM note_topics;

CREATE FUNCTION remove_note_topic() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    DELETE FROM note_topics WHERE note_topic_id = OLD.note_topic_id AND user_id = OLD.user_id;
    IF FOUND THEN
        RETURN OLD;
    END IF;
    RETURN NULL;
END;
$$;

CREATE TRIGGER note_topic_deleted INSTEAD OF DELETE ON user_note_topics
FOR EACH ROW EXECUTE FUNCTION remove_note_topic();

CREATE OR REPLACE FUNCTION delete_note_topic(p_user integer, p_topic integer) RETURNS boolean LANGUAGE sql AS $$
    WITH removed AS (
        DELETE FROM user_note_topics WHERE note_topic_id = p_topic AND user_id = p_user RETURNING 1
    ) SELECT EXISTS (SELECT 1 FROM removed);
$$;

-- Topic pins live on the association. Remove the association and its pin together.
ALTER TABLE chat_topic_channels
    DROP CONSTRAINT chat_topic_channels_topic_id_fkey,
    ADD CONSTRAINT chat_topic_channels_topic_id_fkey
        FOREIGN KEY (topic_id) REFERENCES chat_topics (chat_topic_id) DEFERRABLE INITIALLY DEFERRED;

CREATE FUNCTION clear_channel_topic_links() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    DELETE FROM chat_topic_channels WHERE topic_id = OLD.chat_topic_id;
    RETURN NULL;
END;
$$;

CREATE TRIGGER channel_topic_deleted AFTER DELETE ON chat_topics
FOR EACH ROW EXECUTE FUNCTION clear_channel_topic_links();

CREATE FUNCTION detach_channel_topic(p_user integer, p_topic integer, p_channel integer)
RETURNS boolean LANGUAGE sql AS $$
    WITH removed AS (
        DELETE FROM chat_topic_channels c USING chat_topics t
        WHERE c.topic_id = t.chat_topic_id AND t.user_id = p_user
          AND t.chat_topic_id = p_topic AND c.channel_id = p_channel
        RETURNING 1
    ) SELECT EXISTS (SELECT 1 FROM removed);
$$;

CREATE FUNCTION channels_by_archive(p_user integer, p_archived boolean)
RETURNS TABLE (id integer, title varchar, last_message text, name varchar, surname varchar,
               middle_name varchar, subject varchar, archived boolean, pinned boolean)
LANGUAGE sql STABLE AS $$
    SELECT c.* FROM channels_for_user(p_user) c WHERE c.archived = p_archived
    ORDER BY c.pinned DESC, c.id;
$$;

CREATE FUNCTION current_group_members(p_user integer)
RETURNS SETOF group_members LANGUAGE sql STABLE AS $$
    SELECT * FROM profile_group_members(student_group(p_user));
$$;
