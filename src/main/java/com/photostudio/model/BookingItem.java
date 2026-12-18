package com.photostudio.model;

/** Строка для вставки в booking_equipment. */
public record BookingItem(long equipmentId, int quantity) {
}