CREATE TABLE channel_preferences (
    user_id integer REFERENCES users ON DELETE CASCADE,
    channel_id integer REFERENCES channels ON DELETE CASCADE,
    archived boolean NOT NULL DEFAULT false,
    pinned boolean NOT NULL DEFAULT false,
    PRIMARY KEY(user_id,channel_id)
);
ALTER TABLE chat_topic_channels ADD COLUMN pinned boolean NOT NULL DEFAULT false;
ALTER TABLE notes ADD COLUMN pinned boolean NOT NULL DEFAULT false,
                  ADD COLUMN topic_pinned boolean NOT NULL DEFAULT false;
CREATE FUNCTION clear_note_topic_pin() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF NEW.topic_id IS DISTINCT FROM OLD.topic_id THEN NEW.topic_pinned := false; END IF;
    RETURN NEW;
END;
$$;
CREATE TRIGGER clear_topic_pin BEFORE UPDATE OF topic_id ON notes
FOR EACH ROW EXECUTE FUNCTION clear_note_topic_pin();
