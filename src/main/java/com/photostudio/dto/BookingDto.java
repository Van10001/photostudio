package com.photostudio.dto;

import com.photostudio.model.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record BookingDto(Long id, Long userId, Long hallId, String hallName,
                         LocalDateTime start, LocalDateTime end, BookingStatus status,
                         BigDecimal totalPrice, BigDecimal prepaymentAmount, LocalDateTime createdAt,
                         List<BookingItemDto> items, List<PaymentDto> payments) {
}