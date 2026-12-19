package com.photostudio.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ClientStatRow(String fullName, String email, long bookingsCount,
                            BigDecimal totalSpent, LocalDateTime lastBooking) {
}