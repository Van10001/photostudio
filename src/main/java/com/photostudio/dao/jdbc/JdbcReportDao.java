package com.photostudio.dao.jdbc;

import com.photostudio.dao.ReportDao;
import com.photostudio.model.ClientStatRow;
import com.photostudio.model.EquipmentStatRow;
import com.photostudio.model.RevenueRow;
import com.photostudio.model.UtilizationRow;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class JdbcReportDao implements ReportDao {

    private static final String STATUSES = SqlFragments.REVENUE_BOOKING_STATUSES;

    private final ConnectionFactory connectionFactory;

    public JdbcReportDao(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    @FunctionalInterface
    private interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    /** Выручка по месяцам и залам: JOIN трёх таблиц, GROUP BY, SUM, COUNT, AVG. */
    @Override
    public List<RevenueRow> revenueByHallAndMonth(LocalDateTime from, LocalDateTime toExclusive) {
        String sql = "SELECT DATE_FORMAT(b.start_time, '%Y-%m') AS period, l.name AS location_name, "
                + "h.name AS hall_name, COUNT(*) AS bookings_count, SUM(b.total_price) AS revenue, "
                + "AVG(b.total_price) AS average_check "
                + "FROM bookings b "
                + "JOIN halls h ON h.id = b.hall_id "
                + "JOIN locations l ON l.id = h.location_id "
                + "WHERE b.status IN (" + STATUSES + ") AND b.start_time >= ? AND b.start_time < ? "
                + "GROUP BY DATE_FORMAT(b.start_time, '%Y-%m'), l.id, l.name, h.id, h.name "
                + "ORDER BY period, l.name, h.name";
        return query(sql, "Не удалось построить отчёт по выручке",
                rs -> new RevenueRow(rs.getString("period"), rs.getString("location_name"),
                        rs.getString("hall_name"), rs.getLong("bookings_count"),
                        rs.getBigDecimal("revenue"), rs.getBigDecimal("average_check")),
                from, toExclusive);
    }

    /** Загрузка залов: LEFT JOIN, чтобы залы без броней тоже попали в отчёт с нулями. */
    @Override
    public List<UtilizationRow> hallUtilization(LocalDateTime from, LocalDateTime toExclusive) {
        String sql = "SELECT l.name AS location_name, h.name AS hall_name, COUNT(b.id) AS bookings_count, "
                + "COALESCE(SUM(TIMESTAMPDIFF(HOUR, b.start_time, b.end_time)), 0) AS booked_hours "
                + "FROM halls h "
                + "JOIN locations l ON l.id = h.location_id "
                + "LEFT JOIN bookings b ON b.hall_id = h.id AND b.status IN (" + STATUSES + ") "
                + "AND b.start_time >= ? AND b.start_time < ? "
                + "WHERE h.is_active = TRUE "
                + "GROUP BY l.id, l.name, h.id, h.name "
                + "ORDER BY booked_hours DESC, l.name, h.name";
        return query(sql, "Не удалось построить отчёт по загрузке залов",
                rs -> new UtilizationRow(rs.getString("location_name"), rs.getString("hall_name"),
                        rs.getLong("bookings_count"), rs.getLong("booked_hours")),
                from, toExclusive);
    }

    /** Популярное оборудование: JOIN четырёх таблиц, GROUP BY, SUM, LIMIT. */
    @Override
    public List<EquipmentStatRow> topEquipment(LocalDateTime from, LocalDateTime toExclusive, int limit) {
        String sql = "SELECT l.name AS location_name, e.name AS equipment_name, COUNT(*) AS bookings_count, "
                + "SUM(be.quantity) AS units, "
                + "SUM(be.quantity * e.price_per_hour * TIMESTAMPDIFF(HOUR, b.start_time, b.end_time)) AS revenue "
                + "FROM equipment e "
                + "JOIN locations l ON l.id = e.location_id "
                + "JOIN booking_equipment be ON be.equipment_id = e.id "
                + "JOIN bookings b ON b.id = be.booking_id "
                + "WHERE b.status IN (" + STATUSES + ") AND b.start_time >= ? AND b.start_time < ? "
                + "GROUP BY e.id, e.name, l.id, l.name "
                + "ORDER BY units DESC, revenue DESC, e.name "
                + "LIMIT ?";
        return query(sql, "Не удалось построить отчёт по оборудованию",
                rs -> new EquipmentStatRow(rs.getString("location_name"), rs.getString("equipment_name"),
                        rs.getLong("bookings_count"), rs.getLong("units"), rs.getBigDecimal("revenue")),
                from, toExclusive, limit);
    }

    /** Активные клиенты: GROUP BY с условием на группу (HAVING). */
    @Override
    public List<ClientStatRow> topClients(LocalDateTime from, LocalDateTime toExclusive,
                                          int minBookings, int limit) {
        String sql = "SELECT u.full_name, u.email, COUNT(*) AS bookings_count, "
                + "SUM(b.total_price) AS total_spent, MAX(b.start_time) AS last_booking "
                + "FROM users u "
                + "JOIN bookings b ON b.user_id = u.id "
                + "WHERE b.status IN (" + STATUSES + ") AND b.start_time >= ? AND b.start_time < ? "
                + "GROUP BY u.id, u.full_name, u.email "
                + "HAVING COUNT(*) >= ? "
                + "ORDER BY total_spent DESC, u.full_name "
                + "LIMIT ?";
        return query(sql, "Не удалось построить отчёт по клиентам",
                rs -> new ClientStatRow(rs.getString("full_name"), rs.getString("email"),
                        rs.getLong("bookings_count"), rs.getBigDecimal("total_spent"),
                        rs.getObject("last_booking", LocalDateTime.class)),
                from, toExclusive, minBookings, limit);
    }

    private <T> List<T> query(String sql, String errorMessage, RowMapper<T> mapper, Object... params) {
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                statement.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = statement.executeQuery()) {
                List<T> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(mapper.map(rs));
                }
                return result;
            }
        } catch (SQLException e) {
            throw SqlErrors.translate(errorMessage, e);
        }
    }
}