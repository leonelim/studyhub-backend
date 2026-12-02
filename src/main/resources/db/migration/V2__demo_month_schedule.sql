INSERT INTO schedule_entries
    (group_id, subject_id, teacher_id, start_time, end_time, type, room, date)
SELECT g.id, 1 + (offset_days % 3), 3,
       CASE g.id WHEN 1 THEN TIME '10:20' ELSE TIME '12:15' END,
       CASE g.id WHEN 1 THEN TIME '12:05' ELSE TIME '13:50' END,
       'LESSON', '1-488', CURRENT_DATE + offset_days
FROM groups g CROSS JOIN generate_series(0, 30) AS days(offset_days)
WHERE g.id IN (1, 2)
  AND extract(isodow FROM CURRENT_DATE + offset_days) <= 5
  AND NOT EXISTS (
      SELECT 1 FROM schedule_entries existing
      WHERE existing.date = CURRENT_DATE + offset_days
        AND (existing.group_id = g.id OR existing.teacher_id = 3)
        AND existing.start_time < CASE g.id WHEN 1 THEN TIME '12:05' ELSE TIME '13:50' END
        AND existing.end_time > CASE g.id WHEN 1 THEN TIME '10:20' ELSE TIME '12:15' END
  );
