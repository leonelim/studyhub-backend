package ru.sdevo09.studyhub_backend.controller;

import java.util.HashSet;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ru.sdevo09.studyhub_backend.config.UserDetailsImpl;

@RestController
@RequiredArgsConstructor
@RequestMapping("/notebook")
public class NotebookController {
    private final JdbcClient jdbc;

    public record Block(String id, String text, String title, String emoji) {}
    public record Entry(String title, String description, String emoji, Integer topic_id, Integer lesson_id, List<Block> blocks) {}

    @PostMapping("/notes")
    @Transactional
    public int create(@AuthenticationPrincipal UserDetailsImpl user, @RequestBody Entry entry) {
        validate(user, entry);
        int id = jdbc.sql("""
                insert into notes(user_id,title,content,owner_role,topic_id,lesson_id,emoji)
                values (?, ?, ?, ?::user_role, ?, ?, ?) returning id
                """).params(user.getId(), entry.title().trim(), entry.description(), user.getRole().name(),
                            entry.topic_id(), entry.lesson_id(), entry.emoji()).query(Integer.class).single();
        writeBlocks(id, entry.blocks());
        return id;
    }

    @PutMapping("/notes/{id}")
    @Transactional
    public void update(@AuthenticationPrincipal UserDetailsImpl user, @PathVariable int id, @RequestBody Entry entry) {
        validate(user, entry);
        requireChanged(jdbc.sql("""
                update notes set title=?, content=?, topic_id=?, lesson_id=?, emoji=? where id=? and user_id=?
                """).params(entry.title().trim(), entry.description(), entry.topic_id(), entry.lesson_id(), entry.emoji(), id, user.getId()).update());
        writeBlocks(id, entry.blocks());
    }

    @PutMapping("/notes/{id}/lesson")
    public void linkLesson(@AuthenticationPrincipal UserDetailsImpl user, @PathVariable int id,
                           @RequestParam(required = false) Integer lessonId) {
        requireChanged(jdbc.sql("update notes set lesson_id=? where id=? and user_id=?")
                .params(lessonId, id, user.getId()).update());
    }

    @DeleteMapping("/notes/{id}")
    public void delete(@AuthenticationPrincipal UserDetailsImpl user, @PathVariable int id) {
        requireChanged(jdbc.sql("delete from notes where id=? and user_id=?").params(id, user.getId()).update());
    }

    @GetMapping("/notes/{id}/blocks")
    public List<Block> blocks(@AuthenticationPrincipal UserDetailsImpl user, @PathVariable int id) {
        return jdbc.sql("""
                select b.id,b.text,b.title,b.emoji from note_blocks b join notes n on n.id=b.note_id
                where n.id=? and n.user_id=? order by b.position
                """).params(id, user.getId()).query(Block.class).list();
    }

    public record TopicName(String name) {}
    public record TopicAssignment(List<Integer> note_ids, Integer topic_id) {}

    @PutMapping("/topics/{id}")
    public void rename(@AuthenticationPrincipal UserDetailsImpl user, @PathVariable int id, @RequestBody TopicName topic) {
        if (topic.name() == null || topic.name().isBlank() || topic.name().trim().length() > 255)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        requireChanged(jdbc.sql("update note_topics set title=? where id=? and user_id=?")
                .params(topic.name().trim(),id,user.getId()).update());
    }

    @DeleteMapping("/topics/{id}")
    public void deleteTopic(@AuthenticationPrincipal UserDetailsImpl user, @PathVariable int id) {
        requireChanged(jdbc.sql("delete from note_topics where id=? and user_id=?").params(id,user.getId()).update());
    }

    @PutMapping("/assign-topic")
    @Transactional
    public void assign(@AuthenticationPrincipal UserDetailsImpl user,@RequestBody TopicAssignment assignment) {
        if (assignment.note_ids()==null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        for (int id : assignment.note_ids()) {
            requireChanged(jdbc.sql("""
                    update notes set topic_id=? where id=? and user_id=? and
                    (cast(? as integer) is null or exists(select 1 from note_topics where id=? and user_id=?))
                    """).params(assignment.topic_id(),id,user.getId(),assignment.topic_id(),assignment.topic_id(),user.getId()).update());
        }
    }

    private void validate(UserDetailsImpl user, Entry entry) {
        if (entry.title() == null || entry.title().isBlank() || entry.blocks() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        var ids = new HashSet<String>();
        for (Block block : entry.blocks()) {
            if (block == null || block.id() == null || block.id().isBlank() || !ids.add(block.id()) || block.text() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            }
        }
        if (entry.topic_id() != null && !jdbc.sql("select exists(select 1 from note_topics where id=? and user_id=?)")
                .params(entry.topic_id(),user.getId()).query(Boolean.class).single()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
    }

    private void writeBlocks(int id, List<Block> blocks) {
        jdbc.sql("delete from note_blocks where note_id=?").param(id).update();
        for (int position = 0; position < blocks.size(); position++) {
            Block block = blocks.get(position);
            jdbc.sql("insert into note_blocks(note_id,id,position,title,text,emoji) values (?,?,?,?,?,?)")
                    .params(id, block.id(), position, block.title() == null ? "" : block.title(), block.text(), block.emoji()).update();
        }
    }

    private void requireChanged(int rows) {
        if (rows == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
}
