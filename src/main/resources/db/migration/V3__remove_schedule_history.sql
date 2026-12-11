DROP TRIGGER schedule_changed ON schedule_entries;
DROP FUNCTION log_schedule_change();
DROP TABLE schedule_changes;

CREATE FUNCTION touch_note_for_block() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    UPDATE notes
    SET updated_at = current_timestamp
    WHERE note_id IN (CASE WHEN TG_OP <> 'INSERT' THEN OLD.note_id END,
                      CASE WHEN TG_OP <> 'DELETE' THEN NEW.note_id END);
    RETURN NULL;
END;
$$;

CREATE TRIGGER note_block_changed AFTER INSERT OR UPDATE OR DELETE ON note_blocks
FOR EACH ROW EXECUTE FUNCTION touch_note_for_block();
