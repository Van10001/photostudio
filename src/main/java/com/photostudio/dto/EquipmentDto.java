package com.photostudio.dto;

import java.math.BigDecimal;

public record EquipmentDto(Long id, Long locationId, String name, BigDecimal pricePerHour,
                           Integer totalQuantity, Boolean active) {
}