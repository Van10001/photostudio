package com.photostudio.dto;

import com.photostudio.model.BookingStatus;

import java.time.LocalDate;

public record BookingFilter(Long userId, BookingStatus status, Long hallId, LocalDate from, LocalDate to,
                            String query, BookingSort sort, SortOrder order, int page, int size) {

    public BookingFilter {
        if (sort == null) {
            sort = BookingSort.START;
        }
        if (order == null) {
            order = SortOrder.DESC;
        }
        if (page < 1) {
            page = 1;
        }
        if (size < 1) {
            size = 20;
        }
    }

    /** Копия фильтра, ограниченная одним пользователем (для раздела «Мои брони»). */
    public BookingFilter withUserId(Long newUserId) {
        return new BookingFilter(newUserId, status, hallId, from, to, query, sort, order, page, size);
    }

    public int offset() {
        return (page - 1) * size;
    }
}