package com.photostudio.dto;

import java.math.BigDecimal;

public record HallFilter(String query, Long locationId, Integer minCapacity, BigDecimal maxPrice,
                         boolean activeOnly, HallSort sort, SortOrder order, int page, int size) {

    public HallFilter {
        if (sort == null) {
            sort = HallSort.NAME;
        }
        if (order == null) {
            order = SortOrder.ASC;
        }
        if (page < 1) {
            page = 1;
        }
        if (size < 1) {
            size = 20;
        }
    }

    public static HallFilter all() {
        return new HallFilter(null, null, null, null, false, null, null, 1, 100);
    }

    public int offset() {
        return (page - 1) * size;
    }
}