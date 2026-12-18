package com.photostudio.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Booking(Long id, long userId, long hallId, LocalDateTime startTime, LocalDateTime endTime,
                      BookingStatus status, BigDecimal totalPrice, BigDecimal prepaymentAmount,
                      LocalDateTime createdAt) {
}