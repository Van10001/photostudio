package com.photostudio.exception;

/** Бронь невозможна из-за занятого зала или нехватки оборудования (HTTP 409). */
public class BookingConflictException extends ConflictException {
    public BookingConflictException(String message) {
        super(message);
    }
}