package com.photostudio.dto;

import com.photostudio.model.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BookingSummaryDto(Long id, Long userId, String clientName, String clientEmail,
                                Long hallId, String hallName, LocalDateTime start, LocalDateTime end,
                                BookingStatus status, BigDecimal totalPrice, BigDecimal prepaymentAmount,
                                LocalDateTime createdAt) {
}