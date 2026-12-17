package com.photostudio.dao.jdbc;

import com.photostudio.exception.AppException;
import com.photostudio.exception.ConflictException;
import com.photostudio.exception.DataAccessException;
import com.photostudio.exception.ValidationException;

import java.sql.SQLException;

final class SqlErrors {

    private static final int DUPLICATE_ENTRY = 1062;
    private static final int PARENT_ROW_REFERENCED = 1451;
    private static final int PARENT_ROW_MISSING = 1452;

    private SqlErrors() {
    }

    static AppException translate(String message, SQLException e) {
        return switch (e.getErrorCode()) {
            case DUPLICATE_ENTRY -> new ConflictException("Запись с такими данными уже существует");
            case PARENT_ROW_REFERENCED -> new ConflictException(
                    "Операция невозможна: на запись ссылаются другие данные");
            case PARENT_ROW_MISSING -> new ValidationException("Указана несуществующая связанная запись");
            default -> new DataAccessException(message, e);
        };
    }
}