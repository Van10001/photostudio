package com.photostudio.model;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public enum BookingStatus {
    PENDING_PAYMENT, CONFIRMED, COMPLETED, CANCELLED;

    private static final Map<BookingStatus, Set<BookingStatus>> TRANSITIONS = new EnumMap<>(BookingStatus.class);

    static {
        TRANSITIONS.put(PENDING_PAYMENT, EnumSet.of(CONFIRMED, CANCELLED));
        TRANSITIONS.put(CONFIRMED, EnumSet.of(COMPLETED, CANCELLED));
        TRANSITIONS.put(COMPLETED, EnumSet.noneOf(BookingStatus.class));
        TRANSITIONS.put(CANCELLED, EnumSet.noneOf(BookingStatus.class));
    }

    public boolean canTransitionTo(BookingStatus next) {
        return TRANSITIONS.get(this).contains(next);
    }

    /** Занимает ли бронь время зала и оборудование. */
    public boolean blocksSchedule() {
        return this == PENDING_PAYMENT || this == CONFIRMED;
    }
}