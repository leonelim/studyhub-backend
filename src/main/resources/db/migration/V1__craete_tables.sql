begin;
CREATE TYPE user_role AS ENUM ('STUDENT', 'STUDENT_LEADER', 'TEACHER', 'ADMIN');
CREATE TYPE lesson_type AS ENUM ('LESSON', 'PRACTICE', 'LABORATORY', 'EXAM');
CREATE TYPE priority AS ENUM ('LOW', 'MEDIUM', 'HIGH');
create table users (
    id serial primary key,
    email varchar(255),
    password varchar(255),
    name varchar(255),
    surname varchar(255),
    middle_name varchar(255),
    role user_role,
    profile_picture varchar(255),
    course int
);
create table groups (
    id serial primary key,
    name varchar(30)
);
create table students (
    id int primary key references users(id),
    group_id int references groups(id)
);
create table student_leaders (
    id int primary key references users(id)
);
create table teachers (
    id int primary key references users(id)
);
create table subjects (
    id serial primary key,
    name varchar(50)
);
create table channels (
    id serial primary key,
    teacher_id int references teachers(id),
    group_id int references groups(id),
    subject_id int references subjects(id),
    last_message_id int,
    title varchar(255)
);
create table messages (
    id serial primary key,
    channel_id int references channels(id),
    priority priority,
    text varchar,
    sent_time timestamp
);
ALTER TABLE channels
ADD CONSTRAINT fk_channels_last_message
FOREIGN KEY (last_message_id) REFERENCES messages(id);
CREATE TABLE tests (
    id INTEGER PRIMARY KEY,
    teacherId INTEGER references teachers(id),
    subjectId INTEGER references subjects(id),
    attempts INTEGER,
    time_limit INTERVAL,
    deadline TIMESTAMP
);
CREATE TABLE test_questions (
    id INTEGER PRIMARY KEY,
    test_id INTEGER NOT NULL references tests(id),
    content TEXT,
    points INTEGER
);
CREATE TABLE test_question_options (
    id INTEGER PRIMARY KEY,
    question_id INTEGER NOT NULL references test_questions(id),
    is_correct BOOL,
    content TEXT
);
CREATE TABLE test_sessions (
    id INTEGER PRIMARY KEY,
    test_id INTEGER NOT NULL references tests(id),
    student_id INTEGER references users(id),
    points INTEGER,
    endedAt TIMESTAMP
);
create table schedule_entries(
    id serial primary key,
    group_id int references groups(id),
    subject_id int references subjects(id),
    teacher_id int references teachers(id),
    start_time time,
    end_time time,
    type lesson_type,
    room varchar(30),
    subgroup int,
    date date
);
create table note_topics (
    id serial primary key,
    user_id int references users(id),
    title varchar(255)
);
create table notes (
    id serial primary key,
    user_id int references users(id),
    title varchar,
    content varchar,
    emoji varchar(16),
    owner_role user_role,
    lesson_id int references schedule_entries(id),
    topic_id int references note_topics(id)
);
insert into users
values (default, 'admin@gmail.com',
'$argon2id$v=19$m=16384,t=2,p=1$bkxndU5tZUYwMEZ0dHBYag$MjBn4tch+plpcJ8hZMzyyaJ0Nr3jgJwgodJL26VmQjU',
'', '', '', 'ADMIN', null, null),
(default, 'student@gmail.com',
'$argon2id$v=19$m=16384,t=2,p=1$bkxndU5tZUYwMEZ0dHBYag$MjBn4tch+plpcJ8hZMzyyaJ0Nr3jgJwgodJL26VmQjU',
'Виктор', 'Резнов', 'Николаевич', 'STUDENT', null, 2),
(default, 'teacher@gmail.com',
'$argon2id$v=19$m=16384,t=2,p=1$bkxndU5tZUYwMEZ0dHBYag$MjBn4tch+plpcJ8hZMzyyaJ0Nr3jgJwgodJL26VmQjU',
'Рауль', 'Менендез', 'Владимирович', 'TEACHER', null, null);
insert into subjects values (default, 'Атмосферная физика');
insert into subjects values (default, 'Основы первого канала');
insert into subjects values (default, 'Математика');
insert into groups values (default, 'БПО09и-24-01');
insert into groups values (default, 'БПО09-24-02');
insert into students values (2, 1);
insert into teachers values (3);
insert into schedule_entries values
(default, 1, 1, 3, '10:20', '12:05',
'LESSON', '1-488', null, '2026-12-04'),
(default, 1, 2, 3, '12:15', '13:50',
'LESSON', '1-350', null, '2026-12-04'),
(default, 1, 3, 3, '14:35', '16:10',
'LESSON', '1-350', null, '2026-12-04'),
(default, 1, 1, 3, '10:20', '12:05',
'LESSON', '1-488', null, '2026-12-05'),
(default, 1, 2, 3, '12:15', '13:50',
'LESSON', '1-488', null, '2026-12-15');
insert into note_topics values (default, 2, 'Важно!!!'), (default, 2, 'неважно');
insert into notes values (default, 2, 'Заметка', 'Песков заявил, что Путин открыт к контактам по урегулированию с Европой', '😭', 'STUDENT', 1, null);
insert into notes values (default, 2, 'Заметка2', 'Песков заявил, что Путин открыт к контактам по урегулированию с Европой', '😭', 'STUDENT', null, 1);
insert into notes values (default, 2, 'Заметка3', 'Песков заявил, что Путин открыт к контактам по урегулированию с Европой', '😭', 'STUDENT', null, 2);
insert into channels values (default, 3, 1, 1, null, 'первый канал');
insert into messages values (default, 1, 'LOW', 'всем привет', '2026-12-01 16:15:00.508294+05');
insert into messages values (default, 1, 'MEDIUM', 'всем пока', '2026-12-01 16:15:00.508294+05');
insert into channels values (default, 3, 1, 1, 1, 'второй канал');
commit;
