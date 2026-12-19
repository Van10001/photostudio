package com.photostudio.dto;

public enum BookingSort {
    START("b.start_time"),
    CREATED("b.created_at"),
    TOTAL("b.total_price");

    private final String column;

    BookingSort(String column) {
        this.column = column;
    }

    public String column() {
        return column;
    }
}