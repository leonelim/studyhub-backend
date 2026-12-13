CREATE UNIQUE INDEX users_email_unique ON users (email);
CREATE UNIQUE INDEX students_user_id_unique ON students (user_id);
CREATE UNIQUE INDEX teachers_user_id_unique ON teachers (user_id);

CREATE VIEW user_profiles AS
SELECT u.user_id AS id, u.email, u.name, u.surname, u.middle_name, u.role,
       u.profile_picture, u.birth_date, st.group_id, g.name AS group_name,
       g.study_form, coalesce(g.faculty, t.faculty) AS faculty
FROM users u
LEFT JOIN students st ON st.user_id = u.user_id
LEFT JOIN groups g ON g.group_id = st.group_id
LEFT JOIN teachers t ON t.user_id = u.user_id;

CREATE VIEW group_members AS
SELECT st.group_id, u.user_id AS id, u.name, u.surname, u.middle_name, coalesce(st.is_leader, false) AS is_leader
FROM students st
JOIN users u ON u.user_id = st.user_id;

CREATE VIEW channel_details AS
SELECT c.channel_id AS id, c.group_id, c.teacher_id, c.title, u.name, u.surname,
       u.middle_name, s.name AS subject,
       (SELECT left(m.text, 20) FROM messages m WHERE m.channel_id = c.channel_id
        ORDER BY m.message_id DESC LIMIT 1) AS last_message
FROM channels c
JOIN teachers t ON t.teacher_id = c.teacher_id
JOIN users u ON u.user_id = t.user_id
JOIN subjects s ON s.subject_id = c.subject_id;

CREATE VIEW schedule_details AS
SELECT se.schedule_entry_id AS id, se.group_id, s.name AS subject, se.start_time AS start,
       se.end_time AS "end", se.date, se.type AS lesson_type, se.room, se.subgroup,
       u.name, u.surname, u.middle_name
FROM schedule_entries se
JOIN subjects s ON s.subject_id = se.subject_id
JOIN teachers t ON t.teacher_id = se.teacher_id
JOIN users u ON u.user_id = t.user_id;

CREATE VIEW user_chat_topics AS SELECT chat_topic_id, user_id, name FROM chat_topics;

CREATE FUNCTION auth_user(p_email text)
RETURNS TABLE (id integer, email varchar, password varchar, role user_role)
LANGUAGE sql STABLE AS $$
    SELECT u.user_id, u.email, u.password, u.role FROM users u WHERE u.email = p_email;
$$;

CREATE FUNCTION average_grade(p_user integer) RETURNS numeric
LANGUAGE sql STABLE AS $$
    SELECT round(avg(g.grade), 2)
    FROM academic_grades g JOIN students s ON s.student_id = g.student_id
    WHERE s.user_id = p_user;
$$;

CREATE FUNCTION profile(p_user integer)
RETURNS TABLE (id integer, email varchar, name varchar, surname varchar, middle_name varchar,
               role user_role, profile_picture varchar, birth_date date, group_id integer,
               group_name varchar, study_form varchar, faculty varchar, average_grade numeric)
LANGUAGE sql STABLE AS $$
    SELECT p.*, average_grade(p.id) FROM user_profiles p WHERE p.id = p_user;
$$;

CREATE FUNCTION profile_group_members(p_group integer)
RETURNS SETOF group_members LANGUAGE sql STABLE AS $$
    SELECT * FROM group_members WHERE group_id = p_group ORDER BY surname, name, id;
$$;

CREATE FUNCTION student_group(p_student integer) RETURNS integer
LANGUAGE sql STABLE AS $$
    SELECT group_id FROM students WHERE user_id = p_student;
$$;

CREATE PROCEDURE create_user(
    IN p_email text, IN p_password text, IN p_name text, IN p_surname text,
    IN p_middle_name text, IN p_role text, IN p_birth_date date, IN p_group integer,
    IN p_faculty text, INOUT p_id integer
)
LANGUAGE plpgsql AS $$
BEGIN
    INSERT INTO users (email, password, name, surname, middle_name, role, birth_date)
    VALUES (p_email, p_password, coalesce(p_name, ''), coalesce(p_surname, ''),
            coalesce(p_middle_name, ''), p_role::user_role, p_birth_date)
    ON CONFLICT (email) DO NOTHING
    RETURNING user_id INTO p_id;
    IF p_id IS NULL THEN
        p_id := 0;
        RETURN;
    END IF;
    IF p_role IN ('STUDENT', 'STUDENT_LEADER') THEN
        INSERT INTO students (user_id, group_id, is_leader)
        VALUES (p_id, p_group, p_role = 'STUDENT_LEADER');
    ELSIF p_role = 'TEACHER' THEN
        INSERT INTO teachers (user_id, faculty) VALUES (p_id, coalesce(p_faculty, ''));
    END IF;
END;
$$;

CREATE PROCEDURE create_schedule_entry(
    IN p_group integer, IN p_subject integer, IN p_teacher integer, IN p_start time, IN p_end time,
    IN p_type text, IN p_room text, IN p_subgroup integer, IN p_date date, INOUT p_id integer
)
LANGUAGE sql AS $$
    INSERT INTO schedule_entries (group_id, subject_id, teacher_id, start_time, end_time, type, room, subgroup, date)
    VALUES (p_group, p_subject, p_teacher, p_start, p_end, p_type::lesson_type, p_room, p_subgroup, p_date)
    RETURNING schedule_entry_id;
$$;

CREATE PROCEDURE set_profile_picture(IN p_user integer, IN p_url text)
LANGUAGE sql AS $$
    UPDATE users SET profile_picture = p_url WHERE user_id = p_user;
$$;

CREATE FUNCTION schedule_between(p_group integer, p_from date, p_to date)
RETURNS SETOF schedule_details LANGUAGE sql STABLE AS $$
    SELECT * FROM schedule_details WHERE group_id = p_group AND date BETWEEN p_from AND p_to
    ORDER BY date, start, id;
$$;

CREATE FUNCTION schedule_between_name(p_group text, p_from date, p_to date)
RETURNS SETOF schedule_details LANGUAGE sql STABLE AS $$
    SELECT schedule_details.*
    FROM schedule_details
    JOIN groups on groups.name = p_group
    WHERE date BETWEEN p_from AND p_to
    ORDER BY date, start, id;
$$;

CREATE FUNCTION note_previews(p_user integer, p_topic integer DEFAULT NULL, p_lesson integer DEFAULT NULL)
RETURNS TABLE (id integer, title varchar, text text, preview text, emoji varchar, pinned boolean, topic_pinned boolean)
LANGUAGE sql STABLE AS $$
    SELECT n.note_id, n.title, left(n.text, 20), left(n.text, 20), n.emoji, n.pinned, n.topic_pinned FROM notes n
    WHERE n.user_id = p_user AND (p_topic IS NULL OR n.topic_id = p_topic)
          AND (p_lesson IS NULL OR n.lesson_id = p_lesson)
    ORDER BY CASE WHEN p_topic IS NULL THEN n.pinned ELSE n.topic_pinned END DESC,
             n.updated_at DESC, n.note_id DESC;
$$;

CREATE FUNCTION find_note(p_user integer, p_note integer)
RETURNS TABLE (id integer, title varchar, text varchar, emoji varchar, lesson_id integer, topic_id integer,
               pinned boolean, topic_pinned boolean)
LANGUAGE sql STABLE AS $$
    SELECT note_id, title, text, emoji, lesson_id, topic_id, pinned, topic_pinned FROM notes
    WHERE note_id = p_note AND user_id = p_user;
$$;

CREATE FUNCTION note_topics_for_user(p_user integer)
RETURNS TABLE (id integer, user_id integer, title varchar) LANGUAGE sql STABLE AS $$
    SELECT note_topic_id, user_id, title FROM note_topics WHERE user_id = p_user ORDER BY note_topic_id;
$$;

CREATE FUNCTION create_note(p_user integer, p_title text, p_text text, p_emoji text, p_lesson integer) RETURNS integer
LANGUAGE sql AS $$
    INSERT INTO notes (user_id, title, text, emoji, lesson_id)
    VALUES (p_user, coalesce(p_title, ''), coalesce(p_text, ''), coalesce(p_emoji, ''), p_lesson)
    RETURNING note_id;
$$;

CREATE FUNCTION create_note_topic(p_user integer, p_title text) RETURNS integer LANGUAGE sql AS $$
    INSERT INTO note_topics (user_id, title) VALUES (p_user, p_title) RETURNING note_topic_id;
$$;

CREATE FUNCTION set_note_lesson(p_user integer, p_note integer, p_lesson integer) RETURNS boolean LANGUAGE sql AS $$
    WITH changed AS (
        UPDATE notes SET lesson_id = p_lesson WHERE note_id = p_note AND user_id = p_user RETURNING 1
    ) SELECT EXISTS (SELECT 1 FROM changed);
$$;

CREATE FUNCTION set_note_topic(p_user integer, p_note integer, p_topic integer) RETURNS boolean LANGUAGE sql AS $$
    WITH changed AS (
        UPDATE notes SET topic_id = p_topic
        WHERE note_id = p_note AND user_id = p_user AND
              (p_topic IS NULL OR EXISTS (SELECT 1 FROM note_topics WHERE note_topic_id = p_topic AND user_id = p_user))
        RETURNING 1
    ) SELECT EXISTS (SELECT 1 FROM changed);
$$;

CREATE FUNCTION set_note_pinned(p_user integer, p_note integer, p_pinned boolean) RETURNS boolean LANGUAGE sql AS $$
    WITH changed AS (
        UPDATE notes SET pinned = p_pinned WHERE note_id = p_note AND user_id = p_user RETURNING 1
    ) SELECT EXISTS (SELECT 1 FROM changed);
$$;

CREATE FUNCTION set_note_topic_pinned(p_user integer, p_note integer, p_topic integer, p_pinned boolean)
RETURNS boolean LANGUAGE sql AS $$
    WITH changed AS (
        UPDATE notes SET topic_pinned = p_pinned
        WHERE note_id = p_note AND user_id = p_user AND topic_id = p_topic AND
              EXISTS (SELECT 1 FROM note_topics WHERE note_topic_id = p_topic AND user_id = p_user)
        RETURNING 1
    ) SELECT EXISTS (SELECT 1 FROM changed);
$$;

CREATE FUNCTION delete_note(p_user integer, p_note integer) RETURNS boolean LANGUAGE sql AS $$
    WITH removed AS (DELETE FROM notes WHERE note_id = p_note AND user_id = p_user RETURNING 1)
    SELECT EXISTS (SELECT 1 FROM removed);
$$;

CREATE FUNCTION delete_note_topic(p_user integer, p_topic integer) RETURNS boolean LANGUAGE sql AS $$
    WITH removed AS (DELETE FROM note_topics WHERE note_topic_id = p_topic AND user_id = p_user RETURNING 1)
    SELECT EXISTS (SELECT 1 FROM removed);
$$;

CREATE FUNCTION create_note_block(p_user integer, p_note integer, p_position integer, p_title text, p_text text, p_emoji text)
RETURNS integer LANGUAGE sql AS $$
    INSERT INTO note_blocks (note_id, position, title, text, emoji)
    SELECT note_id, p_position, p_title, p_text, coalesce(p_emoji, '')
    FROM notes WHERE note_id = p_note AND user_id = p_user
    RETURNING note_block_id;
$$;

CREATE FUNCTION delete_note_block(p_user integer, p_note integer, p_block integer) RETURNS boolean LANGUAGE sql AS $$
    WITH removed AS (
        DELETE FROM note_blocks b USING notes n
        WHERE b.note_block_id = p_block AND b.note_id = n.note_id AND n.note_id = p_note AND n.user_id = p_user
        RETURNING 1
    ) SELECT EXISTS (SELECT 1 FROM removed);
$$;

CREATE FUNCTION note_blocks_for_user(p_user integer, p_note integer)
RETURNS TABLE (id integer, "position" integer, title varchar, text varchar, emoji varchar)
LANGUAGE sql STABLE AS $$
    SELECT b.note_block_id, b.position, b.title, b.text, b.emoji
    FROM note_blocks b JOIN notes n ON n.note_id = b.note_id
    WHERE n.user_id = p_user AND n.note_id = p_note ORDER BY b.position;
$$;

CREATE FUNCTION visible_channel(p_user integer, p_teacher integer, p_group integer) RETURNS boolean
LANGUAGE sql STABLE AS $$
    SELECT EXISTS (
        SELECT 1 FROM users u
        LEFT JOIN students s ON s.user_id = u.user_id
        LEFT JOIN teachers t ON t.user_id = u.user_id AND t.teacher_id = p_teacher
        WHERE u.user_id = p_user AND (u.role = 'ADMIN' OR
              (u.role = 'TEACHER' AND t.teacher_id IS NOT NULL) OR
              (u.role IN ('STUDENT', 'STUDENT_LEADER') AND s.group_id = p_group))
    );
$$;

CREATE FUNCTION channels_for_user(p_user integer, p_channel integer DEFAULT NULL, p_topic integer DEFAULT NULL)
RETURNS TABLE (id integer, title varchar, last_message text, name varchar, surname varchar,
               middle_name varchar, subject varchar, archived boolean, pinned boolean)
LANGUAGE sql STABLE AS $$
    SELECT d.id, d.title, d.last_message, d.name, d.surname, d.middle_name, d.subject,
           coalesce(cp.archived, false), coalesce(cp.pinned, false)
    FROM channel_details d LEFT JOIN channel_preferences cp ON cp.channel_id = d.id AND cp.user_id = p_user
    WHERE visible_channel(p_user, d.teacher_id, d.group_id)
          AND (p_channel IS NULL OR d.id = p_channel)
          AND (p_topic IS NULL OR EXISTS (
              SELECT 1 FROM chat_topic_channels ctc JOIN chat_topics t ON t.chat_topic_id = ctc.topic_id
              WHERE ctc.channel_id = d.id AND t.chat_topic_id = p_topic AND t.user_id = p_user
          ))
    ORDER BY coalesce(cp.pinned, false) DESC, d.id;
$$;

CREATE FUNCTION create_channel(p_user integer, p_group integer, p_subject integer, p_title text)
RETURNS integer LANGUAGE sql AS $$
    INSERT INTO channels (teacher_id, group_id, subject_id, title)
    SELECT t.teacher_id, p_group, p_subject, p_title FROM teachers t JOIN users u ON u.user_id = t.user_id
    WHERE u.user_id = p_user AND u.role = 'TEACHER' RETURNING channel_id;
$$;

CREATE FUNCTION send_channel_message(p_user integer, p_channel integer, p_priority text, p_text text)
RETURNS integer LANGUAGE plpgsql AS $$
DECLARE
    new_id integer;
BEGIN
    INSERT INTO messages (channel_id, sender_id, priority, text, sent_time)
    SELECT c.channel_id, u.user_id, p_priority::priority, p_text, current_timestamp
    FROM channels c JOIN users u ON u.user_id = p_user
    LEFT JOIN students s ON s.user_id = u.user_id
    LEFT JOIN teachers t ON t.user_id = u.user_id AND t.teacher_id = c.teacher_id
    WHERE c.channel_id = p_channel AND (
        (u.role = 'TEACHER' AND t.teacher_id IS NOT NULL)
        OR (u.role IN ('STUDENT', 'STUDENT_LEADER') AND s.is_leader AND s.group_id = c.group_id)
    ) RETURNING message_id INTO new_id;
    RETURN new_id;
END;
$$;

CREATE FUNCTION channel_messages(p_user integer, p_channel integer DEFAULT NULL, p_message integer DEFAULT NULL)
RETURNS TABLE (id integer, channel_id integer, priority priority, text varchar, sent_time timestamp)
LANGUAGE sql STABLE AS $$
    SELECT m.message_id, m.channel_id, m.priority, m.text, m.sent_time::timestamp
    FROM messages m JOIN channels c ON c.channel_id = m.channel_id
    WHERE visible_channel(p_user, c.teacher_id, c.group_id)
          AND (p_channel IS NULL OR c.channel_id = p_channel) AND (p_message IS NULL OR m.message_id = p_message)
    ORDER BY m.message_id;
$$;

CREATE FUNCTION create_chat_topic(p_user integer, p_name text) RETURNS integer LANGUAGE sql AS $$
    INSERT INTO chat_topics (user_id, name) VALUES (p_user, p_name) RETURNING chat_topic_id;
$$;

CREATE FUNCTION chat_topics_for_user(p_user integer)
RETURNS SETOF user_chat_topics LANGUAGE sql STABLE AS $$
    SELECT * FROM user_chat_topics WHERE user_id = p_user ORDER BY chat_topic_id;
$$;

CREATE FUNCTION delete_chat_topic(p_user integer, p_topic integer) RETURNS boolean LANGUAGE sql AS $$
    WITH removed AS (
        DELETE FROM user_chat_topics WHERE user_id = p_user AND chat_topic_id = p_topic RETURNING 1
    ) SELECT EXISTS (SELECT 1 FROM removed);
$$;

CREATE FUNCTION attach_channel_topic(p_user integer, p_topic integer, p_channel integer) RETURNS boolean LANGUAGE sql AS $$
    WITH allowed AS (
        SELECT c.channel_id, t.chat_topic_id FROM channels c CROSS JOIN chat_topics t
        WHERE c.channel_id = p_channel AND t.chat_topic_id = p_topic AND t.user_id = p_user
              AND visible_channel(p_user, c.teacher_id, c.group_id)
    ), linked AS (
        INSERT INTO chat_topic_channels (channel_id, topic_id)
        SELECT channel_id, chat_topic_id FROM allowed
        ON CONFLICT (channel_id, topic_id) DO NOTHING
    ) SELECT EXISTS (SELECT 1 FROM allowed);
$$;

CREATE FUNCTION set_channel_preference(p_user integer, p_channel integer, p_archived boolean, p_pinned boolean)
RETURNS boolean LANGUAGE sql AS $$
    WITH changed AS (
        INSERT INTO channel_preferences (user_id, channel_id, archived, pinned)
        SELECT p_user, c.channel_id, coalesce(p_archived, false), coalesce(p_pinned, false) FROM channels c
        WHERE c.channel_id = p_channel AND visible_channel(p_user, c.teacher_id, c.group_id)
        ON CONFLICT (user_id, channel_id) DO UPDATE SET
            archived = coalesce(p_archived, channel_preferences.archived),
            pinned = coalesce(p_pinned, channel_preferences.pinned)
        RETURNING 1
    ) SELECT EXISTS (SELECT 1 FROM changed);
$$;

CREATE FUNCTION maintain_note() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    NEW.updated_at := current_timestamp;
    IF NEW.topic_id IS NULL THEN
        NEW.topic_pinned := false;
    ELSIF TG_OP = 'UPDATE' THEN
        IF OLD.topic_id IS DISTINCT FROM NEW.topic_id THEN
            NEW.topic_pinned := false;
        END IF;
    END IF;
    RETURN NEW;
END;
$$;

CREATE TRIGGER note_updated BEFORE INSERT OR UPDATE ON notes
FOR EACH ROW EXECUTE FUNCTION maintain_note();

CREATE FUNCTION remove_chat_topic() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    DELETE FROM chat_topics WHERE chat_topic_id = OLD.chat_topic_id AND user_id = OLD.user_id;
    IF FOUND THEN
        RETURN OLD;
    END IF;
    RETURN NULL;
END;
$$;

CREATE TRIGGER chat_topic_deleted INSTEAD OF DELETE ON user_chat_topics
FOR EACH ROW EXECUTE FUNCTION remove_chat_topic();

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
CREATE FUNCTION update_user_profile() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    UPDATE users
    SET email         = NEW.email,
        name          = NEW.name,
        surname       = NEW.surname,
        middle_name   = NEW.middle_name,
        profile_picture = NEW.profile_picture,
        birth_date    = NEW.birth_date
    WHERE user_id = OLD.id;

    IF OLD.role IN ('STUDENT', 'STUDENT_LEADER') AND NEW.group_id IS DISTINCT FROM OLD.group_id THEN
        UPDATE students SET group_id = NEW.group_id WHERE user_id = OLD.id;
    END IF;

    IF OLD.role = 'TEACHER' AND NEW.faculty IS DISTINCT FROM OLD.faculty THEN
        UPDATE teachers SET faculty = NEW.faculty WHERE user_id = OLD.id;
    END IF;

    RETURN NEW;
END;
$$;

CREATE TRIGGER user_profiles_update
INSTEAD OF UPDATE ON user_profiles
FOR EACH ROW EXECUTE FUNCTION update_user_profile();
