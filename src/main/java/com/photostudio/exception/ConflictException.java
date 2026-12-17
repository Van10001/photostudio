package com.photostudio.exception;

/** Нарушение уникальности или целостности: дубликат, запись используется другими. */
public class ConflictException extends AppException {
    public ConflictException(String message) {
        super(message);
    }
}