package com.photostudio.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentDto(Long id, BigDecimal amount, LocalDateTime paidAt) {
}