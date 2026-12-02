CREATE TABLE note_blocks (
    note_id integer NOT NULL REFERENCES notes(id) ON DELETE CASCADE,
    id text NOT NULL,
    position integer NOT NULL,
    title text NOT NULL,
    text text NOT NULL,
    emoji text,
    PRIMARY KEY (note_id, id),
    UNIQUE (note_id, position)
);
INSERT INTO note_blocks(note_id, id, position, title, text, emoji)
SELECT id, 'original', 0, '', content, emoji FROM notes WHERE coalesce(content, '') <> '';
