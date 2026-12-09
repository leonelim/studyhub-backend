DROP TABLE test_question_options, test_sessions, test_questions, tests;

CREATE PROCEDURE assign_note_topic(
    IN p_user_id integer,
    IN p_note_id integer,
    IN p_topic_id integer,
    INOUT p_changed boolean DEFAULT false
)
LANGUAGE plpgsql AS $$
BEGIN
    UPDATE notes
    SET topic_id = p_topic_id
    WHERE id = p_note_id
      AND user_id = p_user_id
      AND (
          p_topic_id IS NULL
          OR EXISTS (
              SELECT 1 FROM note_topics
              WHERE id = p_topic_id AND user_id = p_user_id
          )
      );
    p_changed := FOUND;
END;
$$;
