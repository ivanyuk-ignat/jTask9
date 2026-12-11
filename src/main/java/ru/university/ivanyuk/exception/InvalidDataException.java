package ru.university.ivanyuk.exception;

public class InvalidDataException extends BusinessException {
    public InvalidDataException(String message) {
        super(message);
    }
}