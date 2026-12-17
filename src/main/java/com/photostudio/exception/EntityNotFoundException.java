package com.photostudio.exception;

public class EntityNotFoundException extends AppException {
    public EntityNotFoundException(String entity, long id) {
        super(entity + " не найден(а), id=" + id);
    }
}