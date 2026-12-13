BEGIN;
CREATE TYPE user_role AS ENUM ('STUDENT', 'STUDENT_LEADER', 'TEACHER', 'ADMIN');
CREATE TYPE lesson_type AS ENUM ('LESSON', 'PRACTICE', 'LABORATORY', 'EXAM');
CREATE TYPE priority AS ENUM ('LOW', 'MEDIUM', 'HIGH');
CREATE TABLE users (
    user_id serial PRIMARY KEY,
    email varchar(100) not null,
    password varchar(255) not null,
    name varchar(100) not null,
    surname varchar(100) not null,
    middle_name varchar(100)not null,
    role user_role not null,
    profile_picture varchar(255),
    birth_date date not null
);

CREATE TABLE groups (
    group_id serial PRIMARY KEY,
    name varchar(30) not null,
    faculty varchar(100) not null,
    program varchar(100) not null,
    study_form varchar(100) not null,
    start_year integer not null
);

CREATE TABLE subjects (
    subject_id serial PRIMARY KEY,
    name varchar(50) not null,
    semester smallint not null check (semester >= 1 and semester <= 8)
);

CREATE TABLE teachers (
    teacher_id serial primary key,
    user_id integer references users (user_id),
    faculty varchar(50) not null
);

CREATE TABLE students (
    student_id serial primary key,
    user_id integer references users (user_id),
    group_id integer REFERENCES groups (group_id) not null,
    is_leader boolean DEFAULT false not null
);

CREATE TABLE schedule_entries (
    schedule_entry_id serial PRIMARY KEY,
    group_id integer REFERENCES groups (group_id) not null,
    subject_id integer REFERENCES subjects (subject_id) not null,
    teacher_id integer REFERENCES teachers (teacher_id) not null,
    start_time time not null,
    end_time time not null,
    type lesson_type not null,
    room varchar(30),
    subgroup smallint,
    date date not null
);

CREATE TABLE academic_grades (
    academic_grade_id serial primary key,
    student_id integer REFERENCES students (student_id),
    subject_id integer REFERENCES subjects (subject_id),
    grade smallint NOT NULL CHECK (grade BETWEEN 2 AND 5)
);

CREATE TABLE note_topics (
    note_topic_id serial PRIMARY KEY,
    user_id integer REFERENCES users (user_id) not null,
    title varchar(100) not null
);

CREATE TABLE notes (
    note_id serial PRIMARY KEY,
    user_id integer REFERENCES users (user_id) not null,
    topic_id integer REFERENCES note_topics (note_topic_id) ON DELETE SET NULL,
    lesson_id integer REFERENCES schedule_entries (schedule_entry_id),
    title varchar(100) not null,
    text varchar(16384) not null,
    emoji varchar(10) not null,
    updated_at timestamptz NOT NULL DEFAULT current_timestamp,
    pinned boolean NOT NULL DEFAULT false,
    topic_pinned boolean NOT NULL DEFAULT false
);

CREATE TABLE note_blocks (
    note_block_id serial PRIMARY KEY,
    note_id integer NOT NULL REFERENCES notes (note_id) ON DELETE CASCADE,
    position integer NOT NULL,
    title varchar(100) NOT NULL,
    text varchar(16384) NOT NULL,
    emoji varchar(10) not null,
    UNIQUE (note_id, position)
);

CREATE TABLE channels (
    channel_id serial PRIMARY KEY,
    teacher_id integer REFERENCES teachers (teacher_id) not null,
    subject_id integer REFERENCES subjects (subject_id) not null,
    group_id integer REFERENCES groups (group_id) not null,
    title varchar(100) not null
);

CREATE TABLE messages (
    message_id serial PRIMARY KEY,
    channel_id integer REFERENCES channels (channel_id) not null,
    priority priority not null,
    text varchar(16384) not null,
    sent_time timestamptz not null,
    sender_id integer REFERENCES users (user_id) not null
);

CREATE TABLE chat_topics (
    chat_topic_id serial PRIMARY KEY,
    user_id integer NOT NULL REFERENCES users (user_id) ON DELETE CASCADE,
    name varchar(255) NOT NULL CHECK (btrim(name) <> '')
);

CREATE TABLE chat_topic_channels (
    channel_id integer REFERENCES channels (channel_id) ON DELETE CASCADE not null,
    topic_id integer REFERENCES chat_topics (chat_topic_id) ON DELETE CASCADE not null,
    pinned boolean NOT NULL DEFAULT false,
    PRIMARY KEY (channel_id, topic_id)
);

CREATE TABLE channel_preferences (
    user_id integer REFERENCES users (user_id) ON DELETE CASCADE,
    channel_id integer REFERENCES channels (channel_id) ON DELETE CASCADE,
    archived boolean NOT NULL DEFAULT false,
    pinned boolean NOT NULL DEFAULT false,
    PRIMARY KEY (user_id, channel_id)
);

insert into users
values (default, 'admin@gmail.com',
'$argon2id$v=19$m=16384,t=2,p=1$bkxndU5tZUYwMEZ0dHBYag$MjBn4tch+plpcJ8hZMzyyaJ0Nr3jgJwgodJL26VmQjU',
'', '', '', 'ADMIN', null, '2000-01-01'),
(default, 'student@gmail.com',
'$argon2id$v=19$m=16384,t=2,p=1$bkxndU5tZUYwMEZ0dHBYag$MjBn4tch+plpcJ8hZMzyyaJ0Nr3jgJwgodJL26VmQjU',
'Виктор', 'Резнов', 'Николаевич', 'STUDENT', null, '2000-01-01'),
(default, 'teacher@gmail.com',
'$argon2id$v=19$m=16384,t=2,p=1$bkxndU5tZUYwMEZ0dHBYag$MjBn4tch+plpcJ8hZMzyyaJ0Nr3jgJwgodJL26VmQjU',
'Рауль', 'Менендез', 'Владимирович', 'TEACHER', null, '2000-01-01');
insert into subjects (name, semester) values
('Атмосферная физика', 1), ('Основы первого канала', 1), ('Математика', 1);
insert into groups (name, faculty, program, study_form, start_year) values
('БПО09и-24-01', 'IT-институт', 'Информатика и вычислительная техника', 'очная', 2024),
('БПО09-24-02', 'IT-институт', 'Информатика и вычислительная техника', 'очная', 2024);
insert into students (user_id, group_id, is_leader) values (2, 1, false);
insert into teachers (user_id, faculty) values (3, 'IT-институт');
insert into schedule_entries values
(default, 1, 1, 1, '10:20', '12:05',
'LESSON', '1-350', null, '2026-12-04'),
(default, 1, 2, 1, '12:15', '13:50',
'LESSON', '1-350', null, '2026-12-04'),
(default, 1, 3, 1, '14:35', '16:10',
'LESSON', '1-350', null, '2026-12-04'),
(default, 1, 1, 1, '10:20', '12:05',
'LESSON', '1-350', null, '2026-12-05'),
(default, 1, 2, 1, '12:15', '13:50',
'LESSON', '1-350', null, '2026-12-15');
insert into note_topics values (default, 2, 'Важно!!!'), (default, 2, 'неважно');

insert into notes values
(default, 2, null, null,'Адресация подсетей','Для сети на 28 рабочих мест проверить маску /27.','🌐', now(), false, false),
(default, 2, null, null, 'Вопрос на семинар','Чем отличается внешний ключ от ограничения UNIQUE?', '🌐', now(), false, false),
(default, 2, null, null,'Адресация подсетей','Для сети на 28 рабочих мест проверить маску /27.','🌐', now(), false, false);
insert into channels values (default, 1, 1, 1, 'первый канал');
insert into messages values (default, 1, 'LOW', 'всем привет', '2026-12-01 16:15:00.508294+05', 3);
insert into messages values (default, 1, 'MEDIUM', 'всем пока', '2026-12-01 16:15:00.508294+05', 3);
insert into channels values (default, 1, 1, 1, 'второй канал');
commit;
