package com.photostudio.model;

import java.math.BigDecimal;

public record Hall(Long id, long locationId, String name, String description,
                   int areaSqm, int capacity, BigDecimal pricePerHour, boolean active) {
}