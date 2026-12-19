package com.photostudio.model;

import java.math.BigDecimal;

public record EquipmentStatRow(String locationName, String equipmentName,
                               long bookingsCount, long units, BigDecimal revenue) {
}