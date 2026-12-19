package com.photostudio.dao.jdbc;

import com.photostudio.dao.BookingDao;
import com.photostudio.dao.jdbc.SqlFragments.Where;
import com.photostudio.dto.BookingFilter;
import com.photostudio.exception.DataAccessException;
import com.photostudio.model.Booking;
import com.photostudio.model.BookingItem;
import com.photostudio.model.BookingItemDetail;
import com.photostudio.model.BookingRow;
import com.photostudio.model.BookingStatus;
import com.photostudio.model.TimeSlot;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.photostudio.dao.jdbc.SqlFragments.bind;
import static com.photostudio.dao.jdbc.SqlFragments.escapeLike;

public class JdbcBookingDao implements BookingDao {

    private static final String COLUMNS =
            "id, user_id, hall_id, start_time, end_time, status, total_price, prepayment_amount, created_at";

    private static final String SEARCH_COLUMNS =
            "b.id, b.user_id, b.hall_id, b.start_time, b.end_time, b.status, b.total_price, "
                    + "b.prepayment_amount, b.created_at, h.name AS hall_name, "
                    + "u.full_name AS client_name, u.email AS client_email";

    private static final String SEARCH_FROM =
            " FROM bookings b JOIN halls h ON h.id = b.hall_id JOIN users u ON u.id = b.user_id";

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

    @Override
    public List<BookingRow> search(BookingFilter filter) {
        Where where = buildWhere(filter);
        // В SQL подставляются только константы из enum (белый список), не пользовательский текст
        String sql = "SELECT " + SEARCH_COLUMNS + SEARCH_FROM + where.sql()
                + " ORDER BY " + filter.sort().column() + " " + filter.order().name() + ", b.id DESC"
                + " LIMIT ? OFFSET ?";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            int index = bind(statement, where.params());
            statement.setInt(index++, filter.size());
            statement.setInt(index, filter.offset());
            try (ResultSet rs = statement.executeQuery()) {
                List<BookingRow> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(new BookingRow(map(rs), rs.getString("hall_name"),
                            rs.getString("client_name"), rs.getString("client_email")));
                }
                return result;
            }
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось выполнить поиск броней", e);
        }
    }

    @Override
    public long count(BookingFilter filter) {
        Where where = buildWhere(filter);
        String sql = "SELECT COUNT(*)" + SEARCH_FROM + where.sql();
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, where.params());
            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось посчитать брони", e);
        }
    }

    @Override
    public boolean updateStatus(long id, BookingStatus expected, BookingStatus next) {
        try (Connection connection = connectionFactory.getConnection()) {
            return changeStatus(connection, id, expected, next);
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось изменить статус брони", e);
        }
    }

    @Override
    public boolean confirmWithPayment(long bookingId, BigDecimal amount) {
        try (Connection connection = connectionFactory.getConnection()) {
            connection.setAutoCommit(false);
            try {
                if (!changeStatus(connection, bookingId, BookingStatus.PENDING_PAYMENT, BookingStatus.CONFIRMED)) {
                    connection.rollback();
                    return false;
                }
                insertPayment(connection, bookingId, amount);
                connection.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось провести оплату", e);
        }
    }

    private static Where buildWhere(BookingFilter filter) {
        List<String> conditions = new ArrayList<>();
        List<Object> params = new ArrayList<>();

        if (filter.userId() != null) {
            conditions.add("b.user_id = ?");
            params.add(filter.userId());
        }
        if (filter.status() != null) {
            conditions.add("b.status = ?");
            params.add(filter.status().name());
        }
        if (filter.hallId() != null) {
            conditions.add("b.hall_id = ?");
            params.add(filter.hallId());
        }
        if (filter.from() != null) {
            conditions.add("b.start_time >= ?");
            params.add(filter.from().atStartOfDay());
        }
        if (filter.to() != null) {
            conditions.add("b.start_time < ?");
            params.add(filter.to().plusDays(1).atStartOfDay());
        }
        if (filter.query() != null && !filter.query().isBlank()) {
            conditions.add("(h.name LIKE ? OR u.full_name LIKE ? OR u.email LIKE ?)");
            String pattern = "%" + escapeLike(filter.query().trim()) + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }
        String sql = conditions.isEmpty() ? "" : " WHERE " + String.join(" AND ", conditions);
        return new Where(sql, params);
    }

    private boolean changeStatus(Connection connection, long id, BookingStatus expected, BookingStatus next)
            throws SQLException {
        String sql = "UPDATE bookings SET status = ? WHERE id = ? AND status = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, next.name());
            statement.setLong(2, id);
            statement.setString(3, expected.name());
            return statement.executeUpdate() > 0;
        }
    }

    private void insertPayment(Connection connection, long bookingId, BigDecimal amount) throws SQLException {
        String sql = "INSERT INTO payments (booking_id, amount) VALUES (?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, bookingId);
            statement.setBigDecimal(2, amount);
            statement.executeUpdate();
        }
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

    private Booking map(ResultSet rs) throws SQLException {
        return new Booking(rs.getLong("id"), rs.getLong("user_id"), rs.getLong("hall_id"),
                rs.getObject("start_time", LocalDateTime.class), rs.getObject("end_time", LocalDateTime.class),
                BookingStatus.valueOf(rs.getString("status")), rs.getBigDecimal("total_price"),
                rs.getBigDecimal("prepayment_amount"), rs.getObject("created_at", LocalDateTime.class));
    }

    @Override
    public Optional<BookingRow> findRowById(long id) {
        String sql = "SELECT " + SEARCH_COLUMNS + SEARCH_FROM + " WHERE b.id = ?";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new BookingRow(map(rs), rs.getString("hall_name"),
                        rs.getString("client_name"), rs.getString("client_email")));
            }
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось получить бронь", e);
        }
    }
}