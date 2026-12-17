package com.photostudio.dto;

import java.math.BigDecimal;

public record HallDto(Long id, Long locationId, String name, String description,
                      Integer areaSqm, Integer capacity, BigDecimal pricePerHour, Boolean active) {
}