package com.photostudio.dto;

public enum HallSort {
    NAME("h.name"),
    PRICE("h.price_per_hour"),
    CAPACITY("h.capacity");

    private final String column;

    HallSort(String column) {
        this.column = column;
    }

    public String column() {
        return column;
    }
}