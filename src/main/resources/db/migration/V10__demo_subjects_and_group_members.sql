INSERT INTO subjects(name)
SELECT seed.name
FROM (VALUES ('Базы данных'), ('Операционные системы'), ('Программирование')) AS seed(name)
WHERE NOT EXISTS (SELECT 1 FROM subjects s WHERE s.name = seed.name);

WITH roster(email, name, surname, middle_name, birth_date, group_name) AS (
    VALUES
        ('demo-volkov@studyhub.invalid', 'Арсений', 'Волков', 'Олегович', DATE '2006-06-04', 'БПО09и-24-01'),
        ('demo-kotova@studyhub.invalid', 'Дарья', 'Котова', 'Андреевна', DATE '2006-02-17', 'БПО09и-24-01'),
        ('demo-orlov@studyhub.invalid', 'Илья', 'Орлов', 'Сергеевич', DATE '2006-07-12', 'БПО09-24-02'),
        ('demo-belova@studyhub.invalid', 'Мария', 'Белова', 'Игоревна', DATE '2006-03-21', 'БПО09-24-02')
), new_members AS (
    INSERT INTO users(email, password, name, surname, middle_name, birth_date, role, course)
    SELECT r.email, '!', r.name, r.surname, r.middle_name, r.birth_date, 'STUDENT', 2
    FROM roster r JOIN groups g ON g.name = r.group_name
    WHERE NOT EXISTS (SELECT 1 FROM users u WHERE u.email = r.email)
    RETURNING id, email
)
INSERT INTO students(id, group_id)
SELECT m.id, g.id FROM new_members m
JOIN roster r ON r.email = m.email
JOIN groups g ON g.name = r.group_name;
