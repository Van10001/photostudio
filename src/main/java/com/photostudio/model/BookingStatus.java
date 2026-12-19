package com.photostudio.model;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public enum BookingStatus {
    PENDING_PAYMENT("Ожидает оплаты"),
    CONFIRMED("Подтверждена"),
    COMPLETED("Завершена"),
    CANCELLED("Отменена");

    private static final Map<BookingStatus, Set<BookingStatus>> TRANSITIONS = new EnumMap<>(BookingStatus.class);

    static {
        TRANSITIONS.put(PENDING_PAYMENT, EnumSet.of(CONFIRMED, CANCELLED));
        TRANSITIONS.put(CONFIRMED, EnumSet.of(COMPLETED, CANCELLED));
        TRANSITIONS.put(COMPLETED, EnumSet.noneOf(BookingStatus.class));
        TRANSITIONS.put(CANCELLED, EnumSet.noneOf(BookingStatus.class));
    }

    private final String label;

    BookingStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public boolean canTransitionTo(BookingStatus next) {
        return TRANSITIONS.get(this).contains(next);
    }

    /** Занимает ли бронь время зала и оборудование. */
    public boolean blocksSchedule() {
        return this == PENDING_PAYMENT || this == CONFIRMED;
    }

    /** Входит ли бронь в выручку и статистику: подтверждённые и завершённые. */
    public boolean countsAsRevenue() {
        return this == CONFIRMED || this == COMPLETED;
    }
}