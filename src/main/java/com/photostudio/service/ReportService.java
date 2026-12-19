package com.photostudio.service;

import com.photostudio.dto.ReportTable;

import java.time.LocalDate;

public interface ReportService {
    /** Выручка по месяцам и залам за год (по умолчанию текущий). */
    ReportTable revenue(Integer year);

    /** Загрузка залов за период (по умолчанию текущий год). */
    ReportTable utilization(LocalDate from, LocalDate to);

    ReportTable topEquipment(LocalDate from, LocalDate to, Integer limit);

    ReportTable topClients(LocalDate from, LocalDate to, Integer minBookings, Integer limit);
}