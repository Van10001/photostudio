package com.photostudio.model;

import java.math.BigDecimal;

public record Equipment(Long id, long locationId, String name, BigDecimal pricePerHour,
                        int totalQuantity, boolean active) {
}