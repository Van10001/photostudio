package com.photostudio.dto;

import java.time.LocalDateTime;
import java.util.List;

public record BookingRequest(Long hallId, LocalDateTime start, LocalDateTime end, List<ItemRequest> items) {
}