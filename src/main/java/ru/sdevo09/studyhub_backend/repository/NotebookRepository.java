package ru.sdevo09.studyhub_backend.repository;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import ru.sdevo09.studyhub_backend.dto.Block;
import ru.sdevo09.studyhub_backend.dto.Entry;

@Repository
@RequiredArgsConstructor
public class NotebookRepository {
    private final JdbcClient jdbc;

    public int create(int userId, String role, Entry entry) {
        return jdbc.sql("""
                insert into notes(user_id,title,content,owner_role,topic_id,lesson_id,emoji)
                values (?, ?, ?, ?::user_role, ?, ?, ?) returning id
                """).params(userId, entry.title().trim(), entry.description(), role,
                            entry.topic_id(), entry.lesson_id(), entry.emoji()).query(Integer.class).single();
    }

    public int update(int userId, int id, Entry entry) {
        return jdbc.sql("""
                update notes set title=?, content=?, topic_id=?, lesson_id=?, emoji=? where id=? and user_id=?
                """).params(entry.title().trim(), entry.description(), entry.topic_id(), entry.lesson_id(), entry.emoji(), id, userId).update();
    }

    public int linkLesson(int userId, int id, Integer lessonId) {
        return jdbc.sql("update notes set lesson_id=? where id=? and user_id=?")
                .params(lessonId, id, userId).update();
    }

    public int delete(int userId, int id) {
        return jdbc.sql("delete from notes where id=? and user_id=?").params(id, userId).update();
    }

    public List<Block> blocks(int userId, int id) {
        return jdbc.sql("""
                select b.id,b.text,b.title,b.emoji from note_blocks b join notes n on n.id=b.note_id
                where n.id=? and n.user_id=? order by b.position
                """).params(id, userId).query(Block.class).list();
    }

    public int rename(int userId, int id, String title) {
        return jdbc.sql("update note_topics set title=? where id=? and user_id=?")
                .params(title,id,userId).update();
    }

    public int deleteTopic(int userId, int id) {
        return jdbc.sql("delete from note_topics where id=? and user_id=?").params(id,userId).update();
    }

    public int assign(int userId, int id, Integer topicId) {
        return jdbc.sql("""
                    update notes set topic_id=? where id=? and user_id=? and
                    (cast(? as integer) is null or exists(select 1 from note_topics where id=? and user_id=?))
                    """).params(topicId,id,userId,topicId,topicId,userId).update();
    }

    public boolean ownsTopic(int userId, int topicId) {
        return jdbc.sql("select exists(select 1 from note_topics where id=? and user_id=?)")
                .params(topicId,userId).query(Boolean.class).single();
    }

    public void writeBlocks(int id, List<Block> blocks) {
        jdbc.sql("call clear_note_blocks(?)").param(id).update();
        for (int position = 0; position < blocks.size(); position++) {
            Block block = blocks.get(position);
            jdbc.sql("insert into note_blocks(note_id,id,position,title,text,emoji) values (?,?,?,?,?,?)")
                    .params(id, block.id(), position, block.title() == null ? "" : block.title(), block.text(), block.emoji()).update();
        }
    }
}
