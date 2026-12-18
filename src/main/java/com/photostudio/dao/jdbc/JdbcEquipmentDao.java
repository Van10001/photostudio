package com.photostudio.dao.jdbc;

import com.photostudio.dao.EquipmentDao;
import com.photostudio.model.Equipment;
import com.photostudio.model.EquipmentUsage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcEquipmentDao implements EquipmentDao {

    private static final String COLUMNS =
            "e.id, e.location_id, e.name, e.price_per_hour, e.total_quantity, e.is_active";

    /** Сумма единиц, занятых активными бронями на интервал; параметры: конец, начало. */
    private static final String RESERVED_SUBQUERY =
            "SELECT COALESCE(SUM(be.quantity), 0) FROM booking_equipment be "
                    + "JOIN bookings b ON b.id = be.booking_id "
                    + "WHERE be.equipment_id = %s AND b.status IN (" + SqlFragments.ACTIVE_BOOKING_STATUSES + ") "
                    + "AND b.start_time < ? AND b.end_time > ?";

    private final ConnectionFactory connectionFactory;

    public JdbcEquipmentDao(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    @Override
    public Equipment create(Equipment equipment) {
        String sql = "INSERT INTO equipment (location_id, name, price_per_hour, total_quantity, is_active) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, equipment.locationId());
            statement.setString(2, equipment.name());
            statement.setBigDecimal(3, equipment.pricePerHour());
            statement.setInt(4, equipment.totalQuantity());
            statement.setBoolean(5, equipment.active());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return new Equipment(keys.getLong(1), equipment.locationId(), equipment.name(),
                        equipment.pricePerHour(), equipment.totalQuantity(), equipment.active());
            }
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось создать оборудование", e);
        }
    }

    @Override
    public Optional<Equipment> findById(long id) {
        String sql = "SELECT " + COLUMNS + " FROM equipment e WHERE e.id = ?";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось получить оборудование", e);
        }
    }

    @Override
    public List<Equipment> findAll(Long locationId, boolean activeOnly) {
        List<String> conditions = new ArrayList<>();
        if (locationId != null) {
            conditions.add("e.location_id = ?");
        }
        if (activeOnly) {
            conditions.add("e.is_active = TRUE");
        }
        String where = conditions.isEmpty() ? "" : " WHERE " + String.join(" AND ", conditions);
        String sql = "SELECT " + COLUMNS + " FROM equipment e" + where + " ORDER BY e.location_id, e.name";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (locationId != null) {
                statement.setLong(1, locationId);
            }
            try (ResultSet rs = statement.executeQuery()) {
                List<Equipment> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(map(rs));
                }
                return result;
            }
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось получить список оборудования", e);
        }
    }

    @Override
    public List<EquipmentUsage> findWithUsage(long locationId, LocalDateTime start, LocalDateTime end) {
        String sql = "SELECT " + COLUMNS + ", COALESCE((" + String.format(RESERVED_SUBQUERY, "e.id") + "), 0) AS reserved "
                + "FROM equipment e WHERE e.location_id = ? AND e.is_active = TRUE ORDER BY e.name";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, end);
            statement.setObject(2, start);
            statement.setLong(3, locationId);
            try (ResultSet rs = statement.executeQuery()) {
                List<EquipmentUsage> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(new EquipmentUsage(map(rs), rs.getInt("reserved")));
                }
                return result;
            }
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось получить остатки оборудования", e);
        }
    }

    @Override
    public int countReserved(long equipmentId, LocalDateTime start, LocalDateTime end) {
        String sql = String.format(RESERVED_SUBQUERY, "?");
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, equipmentId);
            statement.setObject(2, end);
            statement.setObject(3, start);
            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось посчитать занятое оборудование", e);
        }
    }

    @Override
    public boolean update(Equipment equipment) {
        String sql = "UPDATE equipment SET location_id = ?, name = ?, price_per_hour = ?, "
                + "total_quantity = ?, is_active = ? WHERE id = ?";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, equipment.locationId());
            statement.setString(2, equipment.name());
            statement.setBigDecimal(3, equipment.pricePerHour());
            statement.setInt(4, equipment.totalQuantity());
            statement.setBoolean(5, equipment.active());
            statement.setLong(6, equipment.id());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось обновить оборудование", e);
        }
    }

    @Override
    public boolean delete(long id) {
        String sql = "DELETE FROM equipment WHERE id = ?";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось удалить оборудование", e);
        }
    }

    private Equipment map(ResultSet rs) throws SQLException {
        return new Equipment(rs.getLong("id"), rs.getLong("location_id"), rs.getString("name"),
                rs.getBigDecimal("price_per_hour"), rs.getInt("total_quantity"), rs.getBoolean("is_active"));
    }
}