ALTER TABLE notes ADD COLUMN updated_at timestamptz NOT NULL DEFAULT current_timestamp;

CREATE FUNCTION set_note_update_time() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    NEW.updated_at = current_timestamp;
    RETURN NEW;
END;
$$;

CREATE TRIGGER note_updated BEFORE UPDATE ON notes
FOR EACH ROW EXECUTE FUNCTION set_note_update_time();
