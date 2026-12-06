WITH week AS (SELECT DATE '2026-11-30' AS monday),
slots AS (
    SELECT * FROM (VALUES (0,'LESSON'),(1,'PRACTICE'),(2,'LABORATORY'),(3,'CONFERENCE'),(4,'EXAM')) AS t(day_offset,kind)
)
INSERT INTO schedule_entries(group_id,subject_id,teacher_id,start_time,end_time,type,room,date)
SELECT g.id, 1 + slots.day_offset % 3, 3,
       CASE g.id WHEN 1 THEN TIME '16:20' ELSE TIME '18:05' END,
       CASE g.id WHEN 1 THEN TIME '17:55' ELSE TIME '19:40' END,
       slots.kind::lesson_type,'1-488',week.monday+slots.day_offset
FROM groups g CROSS JOIN slots CROSS JOIN week WHERE g.id IN (1,2);

CREATE TABLE academic_grades (
    student_id integer REFERENCES students(id),
    subject_id integer REFERENCES subjects(id),
    semester_start date NOT NULL,
    grade smallint NOT NULL CHECK (grade BETWEEN 2 AND 5),
    PRIMARY KEY (student_id,subject_id,semester_start)
);
INSERT INTO academic_grades(student_id,subject_id,semester_start,grade)
SELECT s.id,v.subject_id,DATE '2026-09-01',v.grade FROM students s JOIN users u ON u.id=s.id
CROSS JOIN (VALUES (1,5),(2,4),(3,5)) AS v(subject_id,grade)
WHERE u.email='student@gmail.com';
