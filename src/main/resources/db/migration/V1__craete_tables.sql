begin;
CREATE TYPE user_role AS ENUM ('STUDENT', 'TEACHER', 'ADMIN');
create table users (
    id serial primary key,
    login varchar(255),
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
values (default, 'admin',
'$argon2id$v=19$m=16,t=2,p=1$OGdTRGRTM2U4TEJraGk4Sg$ObHLVb4YlOcB6fTKzH0IDg',
'', '', '', 'ADMIN');
commit;
