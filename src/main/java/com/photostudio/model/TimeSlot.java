package com.photostudio.model;

import java.time.LocalDateTime;

public record TimeSlot(LocalDateTime start, LocalDateTime end) {
}