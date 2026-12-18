package com.photostudio.dto;

import java.math.BigDecimal;

public record BookingItemDto(Long equipmentId, String name, BigDecimal pricePerHour, int quantity) {
}