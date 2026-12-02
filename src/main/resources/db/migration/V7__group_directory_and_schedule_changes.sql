ALTER TABLE groups ADD COLUMN faculty text, ADD COLUMN program text, ADD COLUMN study_form text;
UPDATE groups SET faculty='Факультет информационных технологий', program='Программная инженерия', study_form='Очная' WHERE id IN (1,2);
ALTER TABLE users ADD COLUMN birth_date date;
INSERT INTO users(email,password,name,surname,middle_name,role,course)
VALUES ('demo-leader@studyhub.invalid','!','Анна','Соколова','Игоревна','STUDENT_LEADER',2);
INSERT INTO students SELECT id,1 FROM users WHERE email='demo-leader@studyhub.invalid';
INSERT INTO student_leaders SELECT id FROM users WHERE email='demo-leader@studyhub.invalid';
UPDATE users SET birth_date=DATE '2006-04-15' WHERE email='demo-leader@studyhub.invalid';

CREATE TABLE schedule_changes (
    id bigserial PRIMARY KEY, group_id integer NOT NULL REFERENCES groups(id),
    lesson_id integer NOT NULL, lesson_date date NOT NULL, changed_at timestamptz NOT NULL DEFAULT now(),
    summary text NOT NULL
);
CREATE INDEX schedule_changes_group_date ON schedule_changes(group_id,lesson_date);
CREATE FUNCTION log_schedule_change() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF TG_OP='UPDATE' AND NEW IS NOT DISTINCT FROM OLD THEN RETURN NEW; END IF;
    IF TG_OP IN ('UPDATE','DELETE') THEN
        IF TG_OP='DELETE' OR (OLD.group_id, OLD.date) IS DISTINCT FROM (NEW.group_id, NEW.date) THEN
            INSERT INTO schedule_changes(group_id,lesson_id,lesson_date,summary)
            VALUES(OLD.group_id,OLD.id,OLD.date,concat('Занятие снято: ',OLD.date,' ',OLD.start_time));
        END IF;
    END IF;
    IF TG_OP <> 'DELETE' THEN
        INSERT INTO schedule_changes(group_id,lesson_id,lesson_date,summary)
        VALUES(NEW.group_id,NEW.id,NEW.date,concat(CASE WHEN TG_OP='INSERT' THEN 'Добавлено' ELSE 'Изменено' END,
               ' занятие: ',NEW.date,' ',NEW.start_time,', ауд. ',NEW.room));
    END IF;
    RETURN NULL;
END;
$$;
CREATE TRIGGER schedule_change AFTER INSERT OR UPDATE OR DELETE ON schedule_entries
FOR EACH ROW EXECUTE FUNCTION log_schedule_change();
