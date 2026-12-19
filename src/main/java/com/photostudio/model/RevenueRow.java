package com.photostudio.model;

import java.math.BigDecimal;

public record RevenueRow(String period, String locationName, String hallName,
                         long bookingsCount, BigDecimal revenue, BigDecimal averageCheck) {
}