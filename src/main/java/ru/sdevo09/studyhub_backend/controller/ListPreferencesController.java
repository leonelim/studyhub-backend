package ru.sdevo09.studyhub_backend.controller;

import java.util.List;
import java.util.UUID;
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
@RequestMapping("/preferences")
public class ListPreferencesController {
    private final JdbcClient jdbc;
    public record Channel(int id, boolean archived, boolean pinned, boolean topicPinned) {}
    public record Update(List<Integer> ids, Boolean archived, Boolean pinned, UUID scope) {}
    public record Pin(boolean pinned, Integer scope) {}

    @GetMapping("/channels")
    public List<Channel> channels(@AuthenticationPrincipal UserDetailsImpl user) {
        return jdbc.sql("""
                select c.id, coalesce(p.archived,false) archived, coalesce(p.pinned,false) pinned,
                       coalesce(t.pinned,false) topic_pinned from channels c
                left join channel_preferences p on p.channel_id=c.id and p.user_id=?
                left join chat_topic_channels t on t.channel_id=c.id and t.user_id=?
                where c.teacher_id=? or exists(select 1 from students s where s.id=? and s.group_id=c.group_id)
                """).params(user.getId(),user.getId(),user.getId(),user.getId()).query(Channel.class).list();
    }

    @PutMapping("/channels")
    @Transactional
    public void update(@AuthenticationPrincipal UserDetailsImpl user,@RequestBody Update change) {
        if(change.ids()==null || change.ids().isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        var allowed=channels(user).stream().map(Channel::id).collect(java.util.stream.Collectors.toSet());
        if(!allowed.containsAll(change.ids())) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        for(int id:change.ids()) {
            if(change.scope()!=null) {
                if(change.pinned()==null || change.archived()!=null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
                if(jdbc.sql("update chat_topic_channels set pinned=? where channel_id=? and user_id=? and topic_id=?")
                    .params(change.pinned(),id,user.getId(),change.scope()).update()==0) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
            } else {
                jdbc.sql("""
                    insert into channel_preferences(user_id,channel_id,archived,pinned)
                    values (:uid,:id,coalesce(:archive,false),coalesce(:pin,false))
                    on conflict(user_id,channel_id) do update set archived=coalesce(:archive,channel_preferences.archived),
                        pinned=coalesce(:pin,channel_preferences.pinned)
                    """).param("uid",user.getId()).param("id",id).param("archive",change.archived()).param("pin",change.pinned()).update();
            }
        }
    }

    @GetMapping("/notes")
    public List<Integer> pins(@AuthenticationPrincipal UserDetailsImpl user,@RequestParam(required=false) Integer scope) {
        return (scope==null ? jdbc.sql("select id from notes where user_id=? and pinned").param(user.getId())
            : jdbc.sql("select id from notes where user_id=? and topic_id=? and topic_pinned").params(user.getId(),scope)).query(Integer.class).list();
    }

    @PutMapping("/notes/{id}")
    public void pin(@AuthenticationPrincipal UserDetailsImpl user,@PathVariable int id,@RequestBody Pin pin) {
        int rows=(pin.scope()==null ? jdbc.sql("update notes set pinned=? where id=? and user_id=?").params(pin.pinned(),id,user.getId())
            : jdbc.sql("update notes set topic_pinned=? where id=? and user_id=? and topic_id=?").params(pin.pinned(),id,user.getId(),pin.scope())).update();
        if(rows==0) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
}
