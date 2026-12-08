CREATE VIEW directory_profiles AS
SELECT u.id, u.name, u.surname, u.middle_name, u.email, u.profile_picture, u.course,
       g.name AS group_name, g.faculty, g.program, g.study_form
FROM users u
LEFT JOIN students s ON s.id = u.id
LEFT JOIN groups g ON g.id = s.group_id;

CREATE VIEW directory_members AS
SELECT s.group_id, u.id, u.surname, u.name AS given_name,
       concat_ws(' ', u.surname, u.name, u.middle_name) AS name,
       u.birth_date::text AS birth_date, u.role::text AS role, u.profile_picture AS avatar_url
FROM students s JOIN users u ON u.id = s.id;

CREATE VIEW user_chat_topics AS SELECT user_id, id, name FROM chat_topics;

CREATE PROCEDURE save_chat_topic(p_user integer, p_topic uuid, p_name text)
LANGUAGE sql AS $$
    INSERT INTO chat_topics(user_id, id, name) VALUES (p_user, p_topic, p_name)
    ON CONFLICT (user_id, id) DO UPDATE SET name = excluded.name;
$$;

CREATE PROCEDURE clear_note_blocks(p_note integer)
LANGUAGE sql AS $$
    DELETE FROM note_blocks WHERE note_id = p_note;
$$;

CREATE FUNCTION semester_label(p_start date) RETURNS text
LANGUAGE sql IMMUTABLE STRICT AS $$
    SELECT (CASE WHEN extract(month FROM p_start) >= 7 THEN 'Осенний семестр '
                 ELSE 'Весенний семестр ' END) || extract(year FROM p_start)::integer;
$$;

CREATE FUNCTION student_performance(p_student integer)
RETURNS TABLE (semester_start date, period text, score numeric, completed bigint, disciplines text[])
LANGUAGE sql STABLE AS $$
    SELECT a.semester_start, semester_label(a.semester_start), round(avg(a.grade), 2),
           count(*), array_agg(s.name::text ORDER BY s.name)
    FROM academic_grades a JOIN subjects s ON s.id = a.subject_id
    WHERE a.student_id = p_student
    GROUP BY a.semester_start;
$$;

CREATE FUNCTION search_study_groups(p_term text)
RETURNS TABLE (id integer, name varchar, exact_match boolean)
LANGUAGE plpgsql STABLE AS $$
BEGIN
    IF p_term IS NULL OR p_term = '' THEN
        RETURN;
    END IF;
    RETURN QUERY
        SELECT g.id, g.name, (lower(g.name) = lower(p_term) OR g.id::text = p_term)
        FROM groups g
        WHERE strpos(lower(g.name), lower(p_term)) > 0 OR g.id::text = p_term
        ORDER BY 3 DESC, g.name, g.id LIMIT 20;
END;
$$;

-- V7 logs INSERT, UPDATE and DELETE AFTER each row. PostgreSQL uses FOR
-- to specify row/statement granularity, not a separate trigger timing.
CREATE FUNCTION delete_user_chat_topic() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    DELETE FROM chat_topics WHERE user_id = OLD.user_id AND id = OLD.id;
    IF FOUND THEN RETURN OLD; END IF;
    RETURN NULL;
END;
$$;

CREATE TRIGGER delete_user_chat_topic INSTEAD OF DELETE ON user_chat_topics
FOR EACH ROW EXECUTE FUNCTION delete_user_chat_topic();
