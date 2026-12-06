-- The three messages follow the original announcement in each demo channel.
WITH conversations(email, first_line, reply, follow_up) AS (
    VALUES
        ('demo-lapina@studyhub.invalid', 'Выложила таблицу заказов к практикуму.', 'В таблице у заказа может быть несколько строк?', 'Да, каждая строка соответствует одной позиции заказа.'),
        ('demo-belov@studyhub.invalid', 'Добавил пример с тремя процессами.', 'Время поступления берём из первого столбца?', 'Верно. Второй столбец показывает длительность выполнения.'),
        ('demo-sedova@studyhub.invalid', 'В папке занятия появился пример с коллекциями.', 'Для пустого списка нужен отдельный пример?', 'Да, добавьте его после основного примера.'),
        ('demo-nikitina@studyhub.invalid', 'Можно прислать ссылку на прототип прямо в чат.', 'Доступ по ссылке на просмотр подойдёт?', 'Подойдёт. Проверьте, что открывается первый экран.'),
        ('demo-gromov@studyhub.invalid', 'Прикрепил лист с задачами на условную вероятность.', 'В третьей задаче можно нарисовать дерево?', 'Конечно. Подпишите вероятности на каждой ветви.')
), channels_to_fill AS (
    SELECT c.id, c.teacher_id, q.*, m.sent_time,
           (SELECT min(s.id) FROM students s JOIN student_leaders l ON l.id = s.id
            WHERE s.group_id = c.group_id) AS leader_id
    FROM conversations q JOIN users u ON u.email = q.email
    JOIN channels c ON c.teacher_id = u.id AND c.title LIKE '% · %'
    JOIN LATERAL (SELECT min(sent_time) AS sent_time FROM messages WHERE channel_id = c.id) m
        ON m.sent_time IS NOT NULL
)
INSERT INTO messages(channel_id, sender_id, priority, text, sent_time)
SELECT c.id, line.sender, NULL, line.body, c.sent_time + line.minutes * interval '1 minute'
FROM channels_to_fill c
CROSS JOIN LATERAL (VALUES
    (2, c.teacher_id, c.first_line),
    (5, c.leader_id, c.reply),
    (8, c.teacher_id, c.follow_up)
) AS line(minutes, sender, body)
WHERE line.sender IS NOT NULL AND (line.minutes <> 8 OR c.leader_id IS NOT NULL);
