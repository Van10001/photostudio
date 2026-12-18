package com.photostudio.service;

import com.photostudio.exception.ConfigurationException;

import java.time.LocalTime;

public record BookingSettings(int prepaymentPercent, LocalTime workStart, LocalTime workEnd) {

    public BookingSettings {
        if (prepaymentPercent < 1 || prepaymentPercent > 100) {
            throw new ConfigurationException("booking.prepayment.percent должен быть от 1 до 100");
        }
        if (!workStart.isBefore(workEnd)) {
            throw new ConfigurationException("booking.work.start должен быть раньше booking.work.end");
        }
    }
}