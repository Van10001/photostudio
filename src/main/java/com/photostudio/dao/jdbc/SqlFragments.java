package com.photostudio.dao.jdbc;

import com.photostudio.model.BookingStatus;

import java.util.Arrays;
import java.util.stream.Collectors;

final class SqlFragments {

    /** 'PENDING_PAYMENT', 'CONFIRMED': собирается из enum, это константа, а не пользовательский ввод. */
    static final String ACTIVE_BOOKING_STATUSES = Arrays.stream(BookingStatus.values())
            .filter(BookingStatus::blocksSchedule)
            .map(status -> "'" + status.name() + "'")
            .collect(Collectors.joining(", "));

    private SqlFragments() {
    }
}