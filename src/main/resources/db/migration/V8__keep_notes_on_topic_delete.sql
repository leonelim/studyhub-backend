ALTER TABLE notes DROP CONSTRAINT notes_topic_id_fkey;
ALTER TABLE notes ADD CONSTRAINT notes_topic_id_fkey FOREIGN KEY (topic_id) REFERENCES note_topics(id) ON DELETE SET NULL;
