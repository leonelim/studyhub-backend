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
    profile_picture varchar(255)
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
create table notes (
    id serial primary key,
    user_id int references users(id),
    title varchar,
    content varchar,
    emoji varchar(16),
    owner_role user_role,
    lesson_id int references schedule_entries(id)
);
insert into users
values (default, 'admin@gmail.com',
'$argon2id$v=19$m=16384,t=2,p=1$bkxndU5tZUYwMEZ0dHBYag$MjBn4tch+plpcJ8hZMzyyaJ0Nr3jgJwgodJL26VmQjU',
'', '', '', 'ADMIN'),
(default, 'student@gmail.com',
'$argon2id$v=19$m=16384,t=2,p=1$bkxndU5tZUYwMEZ0dHBYag$MjBn4tch+plpcJ8hZMzyyaJ0Nr3jgJwgodJL26VmQjU',
'Виктор', 'Резнов', 'Николаевич', 'STUDENT');
insert into subjects values (default, 'Основы первого канала');
insert into groups values (default, 'БПО09и-24-01');
insert into students values (2, 1);
insert into teachers values (1);
insert into schedule_entries values (default, 1, 1, 1, '10:20', '12:05',
'LESSON', '1-488', null, '2022-02-24');
insert into schedule_entries values (default, 1, 1, 1, '10:20', '12:05',
'LESSON', '1-488', null, '2026-11-29');
insert into notes values (default, 2, 'Заметка', 'Песков заявил, что Путин открыт к контактам по урегулированию с Европой', '😭', 'STUDENT', null);
insert into channels values (default, 1, 1, 1, null, 'первый канал');
commit;
