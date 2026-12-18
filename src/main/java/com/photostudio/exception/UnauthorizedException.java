package com.photostudio.exception;

/** Пользователь не вошёл в систему или ввёл неверные данные (HTTP 401). */
public class UnauthorizedException extends AppException {
    public UnauthorizedException(String message) {
        super(message);
    }
}