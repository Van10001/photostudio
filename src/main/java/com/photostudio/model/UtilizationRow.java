package com.photostudio.model;

public record UtilizationRow(String locationName, String hallName, long bookingsCount, long bookedHours) {
}