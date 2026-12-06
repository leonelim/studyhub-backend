UPDATE users SET birth_date = DATE '2006-09-07'
WHERE email = 'student@gmail.com' AND birth_date IS NULL;

WITH roster(email, name, surname, middle_name, birth_date, group_name) AS (
    VALUES
        ('roster-01@studyhub.invalid', 'Кирилл', 'Мельников', 'Алексеевич', DATE '2006-01-19', 'БПО09и-24-01'),
        ('roster-02@studyhub.invalid', 'Полина', 'Воронова', 'Дмитриевна', DATE '2006-05-03', 'БПО09и-24-01'),
        ('roster-03@studyhub.invalid', 'Михаил', 'Фомин', 'Павлович', DATE '2005-12-22', 'БПО09и-24-01'),
        ('roster-04@studyhub.invalid', 'Ева', 'Крылова', 'Денисовна', DATE '2006-08-09', 'БПО09и-24-01'),
        ('roster-05@studyhub.invalid', 'Денис', 'Калинин', 'Петрович', DATE '2006-09-17', 'БПО09и-24-01'),
        ('roster-06@studyhub.invalid', 'Алина', 'Зуева', 'Олеговна', DATE '2006-10-28', 'БПО09и-24-01'),
        ('roster-07@studyhub.invalid', 'Лев', 'Морозов', 'Ильич', DATE '2005-11-18', 'БПО09и-24-01'),
        ('roster-08@studyhub.invalid', 'Софья', 'Лебедева', 'Романовна', DATE '2006-02-24', 'БПО09и-24-01'),
        ('roster-09@studyhub.invalid', 'Глеб', 'Белов', 'Олегович', DATE '2006-04-08', 'БПО09-24-02'),
        ('roster-10@studyhub.invalid', 'Ксения', 'Савина', 'Михайловна', DATE '2006-03-13', 'БПО09-24-02'),
        ('roster-11@studyhub.invalid', 'Тимур', 'Фролов', 'Евгеньевич', DATE '2005-12-03', 'БПО09-24-02'),
        ('roster-12@studyhub.invalid', 'Таисия', 'Никитина', 'Олеговна', DATE '2006-07-16', 'БПО09-24-02'),
        ('roster-13@studyhub.invalid', 'Яна', 'Боброва', 'Сергеевна', DATE '2006-11-12', 'БПО09-24-02'),
        ('roster-14@studyhub.invalid', 'Матвей', 'Серов', 'Андреевич', DATE '2006-06-18', 'БПО09-24-02'),
        ('roster-15@studyhub.invalid', 'Нина', 'Дорохова', 'Павловна', DATE '2006-02-05', 'БПО09-24-02'),
        ('roster-16@studyhub.invalid', 'Егор', 'Кузьмин', 'Ильич', DATE '2006-05-27', 'БПО09-24-02')
), added AS (
    INSERT INTO users(email, password, name, surname, middle_name, birth_date, role, course)
    SELECT r.email, '!', r.name, r.surname, r.middle_name, r.birth_date, 'STUDENT', 2
    FROM roster r JOIN groups g ON g.name = r.group_name
    RETURNING id, email
)
INSERT INTO students(id, group_id)
SELECT a.id, g.id FROM added a
JOIN roster r ON r.email = a.email
JOIN groups g ON g.name = r.group_name;
