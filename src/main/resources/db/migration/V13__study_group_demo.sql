-- Демосеместр для двух исходных групп. Обновляем только узнаваемые записи из V1.
update subjects set name='Компьютерные сети' where id=1 and name='Атмосферная физика';
update subjects set name='Проектирование интерфейсов' where id=2 and name='Основы первого канала';
update users set name='Андрей',surname='Крылов',middle_name='Павлович'
where email='teacher@gmail.com' and surname='Менендез';
update users set profile_picture='/demo/avatars/krylov.png' where email='teacher@gmail.com' and profile_picture is null;
update users set profile_picture='/demo/avatars/sokolova.png' where email='demo-leader@studyhub.invalid' and profile_picture is null;
update channels set title='Сети · материалы лекций' where id=1 and title='первый канал';
update channels set title='Сети · разбор задач',last_message_id=null where id=2 and title='второй канал';
update messages set text='Схему сети корпуса разбираем на первой практике.' where id=1 and text='всем привет';
update messages set text='Принесите расчёт маски подсети для двух лабораторий.' where id=2 and text='всем пока';
update channels set last_message_id=2 where id=1 and last_message_id is null and title='Сети · материалы лекций';
update note_topics set title=case id when 1 then 'К семинару' else 'Конспекты' end where user_id=2 and ((id=1 and title='Важно!!!') or (id=2 and title='неважно'));
update notes set title=v.title,content=v.body,emoji=v.emoji from (values
 (1,'Адресация подсетей','Для сети на 28 рабочих мест проверить маску /27.','🌐'),
 (2,'Вопрос на семинар','Чем отличается внешний ключ от ограничения UNIQUE?','📌'),
 (3,'План прототипа','Показать пустое состояние, ошибку и успешное сохранение.','✏️')
) v(id,title,body,emoji) where notes.id=v.id and user_id=2 and content like 'Песков заявил%';
update note_blocks b set text=n.content,emoji=n.emoji from notes n where b.note_id=n.id and b.id='original' and b.text like 'Песков заявил%';

do $$
declare
    owner_id integer := (select id from users where email='student@gmail.com');
    leader_id integer := (select id from users where email='demo-leader@studyhub.invalid');
    monday date := date_trunc('week',current_date)::date;
    topic_notes integer;
    topic_chat uuid := 'f579d634-6a79-44f0-b012-65ce5c2b387c';
    unit record;
    teacher integer;
    subject integer;
    channel integer;
    lesson integer;
    note integer;
    last_msg integer;
    g integer;
    w integer;
    day date;
    starts time;
begin
    insert into note_topics(user_id,title) values(owner_id,'Лабораторный практикум') returning id into topic_notes;
    insert into chat_topics(user_id,id,name) values(owner_id,topic_chat,'Практикум');
    for unit in select * from (values
      (0,'Базы данных','Елена','Лапина','Сергеевна','lapina','LABORATORY','Б-214','Нормализация схемы','Разделите сведения о заказах и позициях. На защите покажите, какие аномалии устраняет декомпозиция.','Проверить зависимость цены от товара и даты заказа.','🗂️'),
      (1,'Операционные системы','Игорь','Белов','Олегович','belov','PRACTICE','Б-307','Планирование процессов','Посчитайте среднее время ожидания для FCFS и Round Robin при кванте 4 мс.','Нарисовать диаграммы для трёх процессов и сравнить результаты.','⏱️'),
      (2,'Программирование','Марина','Седова','Ильинична','sedova','LESSON','А-212','Коллекции в Kotlin','Подготовьте пример группировки платежей по месяцам. Отдельно разберём пустой список.','Сравнить groupBy и groupingBy на одном наборе данных.','💻'),
      (3,'Проектирование интерфейсов','Ольга','Никитина','Петровна','nikitina','PRACTICE','А-310','Проверка прототипа','На практику принесите кликабельный сценарий записи на консультацию и три задания для участника.','Записать, на каком шаге участник впервые попросил подсказку.','🎨'),
      (4,'Математика','Сергей','Громов','Игоревич','gromov','LESSON','В-108','Условная вероятность','Решите задачу о двух партиях деталей. На занятии сравним дерево исходов и формулу Байеса.','Проверить, что сумма вероятностей по ветвям равна единице.','📐')
    ) as v(d,discipline,first_name,last_name,middle,slug,kind,room,title,announcement,task,emoji)
    loop
      insert into users(email,password,name,surname,middle_name,role,profile_picture)
        values('demo-'||unit.slug||'@studyhub.invalid','!',unit.first_name,unit.last_name,unit.middle,'TEACHER','/demo/avatars/'||unit.slug||'.png')
        returning id into teacher;
      insert into teachers(id) values(teacher);
      select min(id) into subject from subjects where name=unit.discipline;
      foreach g in array array[1,2] loop
        starts := case when g=1 then time '08:30' else time '14:35' end;
        for w in -2..6 loop
          day := monday+w*7+unit.d;
          if not exists(select from schedule_entries s where s.date=day and (s.group_id=g or s.teacher_id=teacher)
                     and s.start_time<starts+interval '90 minutes' and s.end_time>starts) then
            insert into schedule_entries(group_id,subject_id,teacher_id,start_time,end_time,type,room,date)
            values(g,subject,teacher,starts,starts+interval '90 minutes',unit.kind::lesson_type,unit.room,day);
          end if;
        end loop;
        insert into channels(teacher_id,group_id,subject_id,title) values(teacher,g,subject,unit.discipline||' · '||case when unit.kind='LESSON' then 'лекции' else 'практикум' end) returning id into channel;
        insert into messages(channel_id,sender_id,priority,text,sent_time)
        values(channel,teacher,'MEDIUM',unit.announcement,current_date-2+time '15:20'+unit.d*interval '9 minutes');
        if g=1 then
          insert into messages(channel_id,sender_id,priority,text,sent_time)
          values(channel,leader_id,'LOW','Записала в план группы: '||lower(unit.title)||'. Материалы соберу до занятия.',current_date-1+time '10:05');
        end if;
        insert into messages(channel_id,sender_id,priority,text,sent_time)
        values(channel,teacher,'HIGH',unit.task,current_date-1+time '15:40'+unit.d*interval '7 minutes') returning id into last_msg;
        update channels set last_message_id=last_msg where id=channel;
        if g=1 then
          insert into channel_preferences(user_id,channel_id,archived,pinned) values(owner_id,channel,false,unit.d=0);
          if unit.kind<>'LESSON' then insert into chat_topic_channels values(owner_id,channel,topic_chat,unit.d=1); end if;
          select id into lesson from schedule_entries where group_id=g and subject_id=subject and teacher_id=teacher and date>=current_date order by date,start_time limit 1;
          insert into notes(user_id,title,content,emoji,owner_role,lesson_id,topic_id,pinned,topic_pinned)
          values(owner_id,unit.title,unit.task,unit.emoji,'STUDENT',lesson,topic_notes,unit.d=0,unit.d=1) returning id into note;
          insert into note_blocks values(note,'task',0,'Условие',unit.announcement,unit.emoji),(note,'review',1,'Самопроверка',unit.task,'✅');
          insert into notes(user_id,title,content,owner_role,lesson_id) values(teacher,'К занятию: '||unit.title,unit.announcement,'TEACHER',lesson);
        end if;
      end loop;
    end loop;
    insert into channel_preferences(user_id,channel_id,archived,pinned)
    select owner_id,id,true,false from channels where id=2 and title='Сети · разбор задач' on conflict do nothing;
end $$;
