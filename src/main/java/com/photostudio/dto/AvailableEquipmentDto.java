package com.photostudio.dto;

import java.math.BigDecimal;

public record AvailableEquipmentDto(Long id, String name, BigDecimal pricePerHour,
                                    int totalQuantity, int availableQuantity) {
}