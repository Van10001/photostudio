package com.photostudio.model;

import java.math.BigDecimal;

/** Оборудование в брони вместе с названием и ценой (результат JOIN). */
public record BookingItemDetail(long equipmentId, String equipmentName, BigDecimal pricePerHour, int quantity) {
}