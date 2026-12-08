package ru.sdevo09.studyhub_backend.dto;

import java.util.List;

public record Profile(String name, String surname, String middleName, String email, String profilePicture, Integer course, String groupName, String faculty, String program, String studyForm, List<Performance> academicPerformance) {}
