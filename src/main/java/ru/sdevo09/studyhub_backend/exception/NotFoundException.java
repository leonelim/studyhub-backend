package ru.sdevo09.studyhub_backend.exception;

public class NotFoundException extends RuntimeException {
    public NotFoundException() {
        super("Requested resource not found");
    }
}
