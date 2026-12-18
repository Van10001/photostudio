package com.photostudio.dao.jdbc;

import com.photostudio.dao.BookingDao;
import com.photostudio.exception.DataAccessException;
import com.photostudio.model.Booking;
import com.photostudio.model.BookingItem;
import com.photostudio.model.BookingItemDetail;
import com.photostudio.model.BookingStatus;
import com.photostudio.model.TimeSlot;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcBookingDao implements BookingDao {

    private static final String COLUMNS =
            "id, user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at";

    private final ConnectionFactory connectionFactory;

    public JdbcBookingDao(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    @Override
    public Booking create(Booking booking, List<BookingItem> items) {
        long bookingId;
        try (Connection connection = connectionFactory.getConnection()) {
            connection.setAutoCommit(false);
            try {
                bookingId = insertBooking(connection, booking);
                insertItems(connection, bookingId, items);
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                // Если не записалась хотя бы одна из частей, откатываем всё: не будет «брони без оборудования»
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось создать бронь", e);
        }
        return findById(bookingId)
                .orElseThrow(() -> new DataAccessException("Созданная бронь не найдена в БД", null));
    }

    private long insertBooking(Connection connection, Booking booking) throws SQLException {
        String sql = "INSERT INTO bookings (user_id, hall_id, start_time, end_time, status, "
                + "total_price, prepayment_amount) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, booking.userId());
            statement.setLong(2, booking.hallId());
            statement.setObject(3, booking.startTime());
            statement.setObject(4, booking.endTime());
            statement.setString(5, booking.status().name());
            statement.setBigDecimal(6, booking.totalPrice());
            statement.setBigDecimal(7, booking.prepaymentAmount());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return keys.getLong(1);
            }
        }
    }

    private void insertItems(Connection connection, long bookingId, List<BookingItem> items) throws SQLException {
        if (items.isEmpty()) {
            return;
        }
        String sql = "INSERT INTO booking_equipment (booking_id, equipment_id, quantity) VALUES (?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (BookingItem item : items) {
                statement.setLong(1, bookingId);
                statement.setLong(2, item.equipmentId());
                statement.setInt(3, item.quantity());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    @Override
    public Optional<Booking> findById(long id) {
        String sql = "SELECT " + COLUMNS + " FROM bookings WHERE id = ?";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось получить бронь", e);
        }
    }

    @Override
    public List<BookingItemDetail> findItems(long bookingId) {
        String sql = "SELECT be.equipment_id, e.name, e.price_per_hour, be.quantity "
                + "FROM booking_equipment be JOIN equipment e ON e.id = be.equipment_id "
                + "WHERE be.booking_id = ? ORDER BY e.name";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, bookingId);
            try (ResultSet rs = statement.executeQuery()) {
                List<BookingItemDetail> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(new BookingItemDetail(rs.getLong("equipment_id"), rs.getString("name"),
                            rs.getBigDecimal("price_per_hour"), rs.getInt("quantity")));
                }
                return result;
            }
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось получить оборудование брони", e);
        }
    }

    @Override
    public boolean existsOverlap(long hallId, LocalDateTime start, LocalDateTime end) {
        String sql = "SELECT 1 FROM bookings WHERE hall_id = ? AND status IN ("
                + SqlFragments.ACTIVE_BOOKING_STATUSES + ") AND start_time < ? AND end_time > ? LIMIT 1";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, hallId);
            statement.setObject(2, end);
            statement.setObject(3, start);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось проверить занятость зала", e);
        }
    }

    @Override
    public List<TimeSlot> findBusySlots(long hallId, LocalDateTime from, LocalDateTime to) {
        String sql = "SELECT start_time, end_time FROM bookings WHERE hall_id = ? AND status IN ("
                + SqlFragments.ACTIVE_BOOKING_STATUSES + ") AND start_time < ? AND end_time > ? "
                + "ORDER BY start_time";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, hallId);
            statement.setObject(2, to);
            statement.setObject(3, from);
            try (ResultSet rs = statement.executeQuery()) {
                List<TimeSlot> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(new TimeSlot(rs.getObject("start_time", LocalDateTime.class),
                            rs.getObject("end_time", LocalDateTime.class)));
                }
                return result;
            }
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось получить занятые интервалы", e);
        }
    }

    private Booking map(ResultSet rs) throws SQLException {
        return new Booking(rs.getLong("id"), rs.getLong("user_id"), rs.getLong("hall_id"),
                rs.getObject("start_time", LocalDateTime.class), rs.getObject("end_time", LocalDateTime.class),
                BookingStatus.valueOf(rs.getString("status")), rs.getBigDecimal("total_price"),
                rs.getBigDecimal("prepayment_amount"), rs.getObject("created_at", LocalDateTime.class));
    }
}