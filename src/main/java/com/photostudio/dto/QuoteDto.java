package com.photostudio.dto;

import java.math.BigDecimal;

public record QuoteDto(long hours, BigDecimal hallCost, BigDecimal equipmentCost,
                       BigDecimal total, BigDecimal prepayment, int prepaymentPercent) {
}