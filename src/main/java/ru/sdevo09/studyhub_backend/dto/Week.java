package ru.sdevo09.studyhub_backend.dto;

import java.util.List;

public record Week(int number, List<Day> days) {}
