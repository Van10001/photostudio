package com.photostudio.exception;

/** Операция недопустима для текущего статуса брони (HTTP 409). */
public class InvalidStatusTransitionException extends ConflictException {
    public InvalidStatusTransitionException(String message) {
        super(message);
    }
}