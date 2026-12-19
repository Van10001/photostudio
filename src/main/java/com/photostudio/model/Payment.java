package com.photostudio.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Payment(Long id, long bookingId, BigDecimal amount, LocalDateTime paidAt) {
}