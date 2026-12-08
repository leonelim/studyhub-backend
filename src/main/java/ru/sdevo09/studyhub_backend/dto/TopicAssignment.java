package ru.sdevo09.studyhub_backend.dto;

import java.util.List;

public record TopicAssignment(List<Integer> note_ids, Integer topic_id) {}
