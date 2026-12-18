package com.photostudio.dto;

import com.photostudio.model.TimeSlot;

import java.util.List;

public record AvailabilityDto(String workStart, String workEnd, List<TimeSlot> busy) {
}