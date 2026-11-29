begin;
CREATE TYPE user_role AS ENUM ('STUDENT', 'TEACHER', 'ADMIN');
create table users (
    id serial primary key,
    email varchar(255),
    password varchar(255),
    name varchar(255),
    surname varchar(255),
    middle_name varchar(255),
    role user_role
);
create table notes (
    id serial primary key,
    user_id int references users(id),
    content varchar(255)
);
insert into users
values (default, 'admin@gmail.com',
'$argon2id$v=19$m=16384,t=2,p=1$bkxndU5tZUYwMEZ0dHBYag$MjBn4tch+plpcJ8hZMzyyaJ0Nr3jgJwgodJL26VmQjU',
'', '', '', 'ADMIN');
commit;
