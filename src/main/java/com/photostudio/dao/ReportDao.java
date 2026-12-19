package com.photostudio.dao;

import com.photostudio.model.ClientStatRow;
import com.photostudio.model.EquipmentStatRow;
import com.photostudio.model.RevenueRow;
import com.photostudio.model.UtilizationRow;

import java.time.LocalDateTime;
import java.util.List;

/** Агрегирующие запросы. Период задаётся как [from; toExclusive) по времени начала брони. */
public interface ReportDao {
    List<RevenueRow> revenueByHallAndMonth(LocalDateTime from, LocalDateTime toExclusive);

    List<UtilizationRow> hallUtilization(LocalDateTime from, LocalDateTime toExclusive);

    List<EquipmentStatRow> topEquipment(LocalDateTime from, LocalDateTime toExclusive, int limit);

    List<ClientStatRow> topClients(LocalDateTime from, LocalDateTime toExclusive, int minBookings, int limit);
}