CREATE TABLE chat_topics (
    user_id integer NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    id uuid NOT NULL,
    name varchar(255) NOT NULL CHECK (length(trim(name)) > 0),
    PRIMARY KEY (user_id, id)
);
