package com.photostudio.service.impl;

import com.photostudio.dao.ReportDao;
import com.photostudio.dto.ReportTable;
import com.photostudio.exception.ValidationException;
import com.photostudio.model.ClientStatRow;
import com.photostudio.model.EquipmentStatRow;
import com.photostudio.model.RevenueRow;
import com.photostudio.model.UtilizationRow;
import com.photostudio.service.BookingSettings;
import com.photostudio.service.ReportService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import static com.photostudio.dto.ReportTable.row;

public class ReportServiceImpl implements ReportService {

    private static final int MAX_PERIOD_DAYS = 1100;
    private static final int DEFAULT_LIMIT = 10;
    private static final int MAX_LIMIT = 100;
    private static final int MAX_MIN_BOOKINGS = 1000;
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private static final String REVENUE_NOTE = "подтверждённые и завершённые";

    private final ReportDao reportDao;
    private final BookingSettings settings;

    public ReportServiceImpl(ReportDao reportDao, BookingSettings settings) {
        this.reportDao = reportDao;
        this.settings = settings;
    }

    private record Period(LocalDate from, LocalDate to) {
        LocalDateTime start() {
            return from.atStartOfDay();
        }

        LocalDateTime endExclusive() {
            return to.plusDays(1).atStartOfDay();
        }

        long days() {
            return ChronoUnit.DAYS.between(from, to) + 1;
        }

        String label() {
            return DATE.format(from) + " — " + DATE.format(to);
        }

        String fileSuffix() {
            return from + "_" + to;
        }
    }

    @Override
    public ReportTable revenue(Integer year) {
        int y = (year == null) ? LocalDate.now().getYear() : year;
        if (y < 2000 || y > 2100) {
            throw new ValidationException("Год должен быть от 2000 до 2100");
        }
        List<RevenueRow> data = reportDao.revenueByHallAndMonth(
                LocalDate.of(y, 1, 1).atStartOfDay(), LocalDate.of(y + 1, 1, 1).atStartOfDay());

        List<List<Object>> rows = new ArrayList<>();
        long totalBookings = 0;
        BigDecimal totalRevenue = BigDecimal.ZERO;
        for (RevenueRow r : data) {
            rows.add(row(r.period(), r.locationName(), r.hallName(), r.bookingsCount(),
                    money(r.revenue()), money(r.averageCheck())));
            totalBookings += r.bookingsCount();
            totalRevenue = totalRevenue.add(r.revenue());
        }
        if (!data.isEmpty()) {
            rows.add(row("Итого", "", "", totalBookings, money(totalRevenue),
                    average(totalRevenue, totalBookings)));
        }
        return new ReportTable("revenue-" + y + ".csv", "Выручка по залам и месяцам, " + y + " год",
                List.of(row("Учитываются брони", REVENUE_NOTE)),
                List.of("Месяц", "Локация", "Зал", "Броней", "Выручка", "Средний чек"), rows);
    }

    @Override
    public ReportTable utilization(LocalDate from, LocalDate to) {
        Period period = resolvePeriod(from, to);
        long workHours = Duration.between(settings.workStart(), settings.workEnd()).toHours();
        long availablePerHall = period.days() * workHours;

        List<List<Object>> rows = new ArrayList<>();
        long totalBooked = 0;
        long totalBookings = 0;
        List<UtilizationRow> data = reportDao.hallUtilization(period.start(), period.endExclusive());
        for (UtilizationRow r : data) {
            rows.add(row(r.locationName(), r.hallName(), r.bookingsCount(), r.bookedHours(),
                    availablePerHall, percent(r.bookedHours(), availablePerHall)));
            totalBooked += r.bookedHours();
            totalBookings += r.bookingsCount();
        }
        if (!data.isEmpty()) {
            long totalAvailable = availablePerHall * data.size();
            rows.add(row("Итого", "", totalBookings, totalBooked, totalAvailable,
                    percent(totalBooked, totalAvailable)));
        }
        return new ReportTable("utilization-" + period.fileSuffix() + ".csv", "Загрузка залов",
                List.of(row("Период", period.label()),
                        row("Рабочее время", settings.workStart() + "–" + settings.workEnd()),
                        row("Учитываются брони", REVENUE_NOTE)),
                List.of("Локация", "Зал", "Броней", "Занято, ч", "Доступно, ч", "Загрузка, %"), rows);
    }

    @Override
    public ReportTable topEquipment(LocalDate from, LocalDate to, Integer limit) {
        Period period = resolvePeriod(from, to);
        int top = resolveLimit(limit);
        List<List<Object>> rows = new ArrayList<>();
        for (EquipmentStatRow r : reportDao.topEquipment(period.start(), period.endExclusive(), top)) {
            rows.add(row(r.locationName(), r.equipmentName(), r.bookingsCount(), r.units(), money(r.revenue())));
        }
        return new ReportTable("top-equipment-" + period.fileSuffix() + ".csv", "Популярное оборудование",
                List.of(row("Период", period.label()),
                        row("Учитываются брони", REVENUE_NOTE),
                        row("Выручка считается", "по текущим ценам оборудования")),
                List.of("Локация", "Оборудование", "Броней", "Выдано единиц", "Выручка"), rows);
    }

    @Override
    public ReportTable topClients(LocalDate from, LocalDate to, Integer minBookings, Integer limit) {
        Period period = resolvePeriod(from, to);
        int top = resolveLimit(limit);
        int min = (minBookings == null) ? 1 : minBookings;
        if (min < 1 || min > MAX_MIN_BOOKINGS) {
            throw new ValidationException("Минимальное число броней должно быть от 1 до " + MAX_MIN_BOOKINGS);
        }
        List<List<Object>> rows = new ArrayList<>();
        for (ClientStatRow r : reportDao.topClients(period.start(), period.endExclusive(), min, top)) {
            rows.add(row(r.fullName(), r.email(), r.bookingsCount(), money(r.totalSpent()),
                    DATE_TIME.format(r.lastBooking())));
        }
        return new ReportTable("top-clients-" + period.fileSuffix() + ".csv", "Активные клиенты",
                List.of(row("Период", period.label()),
                        row("Учитываются брони", REVENUE_NOTE),
                        row("Минимум броней", min)),
                List.of("Клиент", "Email", "Броней", "Потрачено", "Последняя бронь"), rows);
    }

    private static Period resolvePeriod(LocalDate from, LocalDate to) {
        if (from == null && to == null) {
            int year = LocalDate.now().getYear();
            return new Period(LocalDate.of(year, 1, 1), LocalDate.of(year, 12, 31));
        }
        if (from == null || to == null) {
            throw new ValidationException("Укажите обе даты периода: from и to");
        }
        if (to.isBefore(from)) {
            throw new ValidationException("Дата to не может быть раньше from");
        }
        if (ChronoUnit.DAYS.between(from, to) > MAX_PERIOD_DAYS) {
            throw new ValidationException("Период не может быть длиннее " + MAX_PERIOD_DAYS + " дней");
        }
        return new Period(from, to);
    }

    private static int resolveLimit(Integer limit) {
        int value = (limit == null) ? DEFAULT_LIMIT : limit;
        if (value < 1 || value > MAX_LIMIT) {
            throw new ValidationException("Лимит должен быть от 1 до " + MAX_LIMIT);
        }
        return value;
    }

    private static BigDecimal money(BigDecimal value) {
        return (value == null ? BigDecimal.ZERO : value).setScale(2, RoundingMode.HALF_UP);
    }

    private static BigDecimal average(BigDecimal total, long count) {
        if (count == 0) {
            return money(BigDecimal.ZERO);
        }
        return total.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
    }

    private static BigDecimal percent(long part, long whole) {
        if (whole == 0) {
            return BigDecimal.ZERO.setScale(1);
        }
        return BigDecimal.valueOf(part * 100).divide(BigDecimal.valueOf(whole), 1, RoundingMode.HALF_UP);
    }
}