package ru.sdevo09.studyhub_backend.dto;

import java.util.List;

public record Calendar(int groupId, String groupName, List<Week> weeks) {}
