package ru.sdevo09.studyhub_backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ProfileDto(UserDto user, LocalDate birthDate, Integer groupId, String groupName,
                         String studyForm, String faculty, BigDecimal averageGrade,
                         List<GroupMemberDto> groupMembers) {}
