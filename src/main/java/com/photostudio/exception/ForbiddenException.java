package com.photostudio.exception;

/** Пользователь вошёл, но у него нет прав на операцию (HTTP 403). */
public class ForbiddenException extends AppException {
    public ForbiddenException(String message) {
        super(message);
    }
}