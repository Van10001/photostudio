package com.photostudio.dao.jdbc;

import com.photostudio.dao.HallDao;
import com.photostudio.dto.HallFilter;
import com.photostudio.model.Hall;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcHallDao implements HallDao {

    private static final String COLUMNS =
            "h.id, h.location_id, h.name, h.description, h.area_sqm, h.capacity, h.price_per_hour, h.is_active";

    private final ConnectionFactory connectionFactory;

    public JdbcHallDao(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    @Override
    public Hall create(Hall hall) {
        String sql = "INSERT INTO halls (location_id, name, description, area_sqm, capacity, "
                + "price_per_hour, is_active) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, hall.locationId());
            statement.setString(2, hall.name());
            statement.setString(3, hall.description());
            statement.setInt(4, hall.areaSqm());
            statement.setInt(5, hall.capacity());
            statement.setBigDecimal(6, hall.pricePerHour());
            statement.setBoolean(7, hall.active());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return new Hall(keys.getLong(1), hall.locationId(), hall.name(), hall.description(),
                        hall.areaSqm(), hall.capacity(), hall.pricePerHour(), hall.active());
            }
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось создать зал", e);
        }
    }

    @Override
    public Optional<Hall> findById(long id) {
        String sql = "SELECT " + COLUMNS + " FROM halls h WHERE h.id = ?";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось получить зал", e);
        }
    }

    @Override
    public List<Hall> search(HallFilter filter) {
        Where where = buildWhere(filter);
        // В SQL подставляются только константы из enum (белый список), не пользовательский текст
        String sql = "SELECT " + COLUMNS + " FROM halls h" + where.sql()
                + " ORDER BY " + filter.sort().column() + " " + filter.order().name() + ", h.id"
                + " LIMIT ? OFFSET ?";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            int index = bind(statement, where.params());
            statement.setInt(index++, filter.size());
            statement.setInt(index, filter.offset());
            try (ResultSet rs = statement.executeQuery()) {
                List<Hall> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(map(rs));
                }
                return result;
            }
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось выполнить поиск залов", e);
        }
    }

    @Override
    public long count(HallFilter filter) {
        Where where = buildWhere(filter);
        String sql = "SELECT COUNT(*) FROM halls h" + where.sql();
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, where.params());
            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось посчитать залы", e);
        }
    }

    @Override
    public boolean update(Hall hall) {
        String sql = "UPDATE halls SET location_id = ?, name = ?, description = ?, area_sqm = ?, "
                + "capacity = ?, price_per_hour = ?, is_active = ? WHERE id = ?";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, hall.locationId());
            statement.setString(2, hall.name());
            statement.setString(3, hall.description());
            statement.setInt(4, hall.areaSqm());
            statement.setInt(5, hall.capacity());
            statement.setBigDecimal(6, hall.pricePerHour());
            statement.setBoolean(7, hall.active());
            statement.setLong(8, hall.id());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось обновить зал", e);
        }
    }

    @Override
    public boolean delete(long id) {
        String sql = "DELETE FROM halls WHERE id = ?";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось удалить зал", e);
        }
    }

    private record Where(String sql, List<Object> params) {
    }

    private static Where buildWhere(HallFilter filter) {
        List<String> conditions = new ArrayList<>();
        List<Object> params = new ArrayList<>();

        if (filter.activeOnly()) {
            conditions.add("h.is_active = TRUE");
        }
        if (filter.query() != null && !filter.query().isBlank()) {
            conditions.add("(h.name LIKE ? OR h.description LIKE ?)");
            String pattern = "%" + escapeLike(filter.query().trim()) + "%";
            params.add(pattern);
            params.add(pattern);
        }
        if (filter.locationId() != null) {
            conditions.add("h.location_id = ?");
            params.add(filter.locationId());
        }
        if (filter.minCapacity() != null) {
            conditions.add("h.capacity >= ?");
            params.add(filter.minCapacity());
        }
        if (filter.maxPrice() != null) {
            conditions.add("h.price_per_hour <= ?");
            params.add(filter.maxPrice());
        }
        String sql = conditions.isEmpty() ? "" : " WHERE " + String.join(" AND ", conditions);
        return new Where(sql, params);
    }

    /** Экранирует спецсимволы LIKE, чтобы «%» и «_» в запросе искались как обычные символы. */
    private static String escapeLike(String text) {
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    /** Проставляет параметры по порядку, возвращает индекс следующего свободного параметра. */
    private static int bind(PreparedStatement statement, List<Object> params) throws SQLException {
        int index = 1;
        for (Object param : params) {
            statement.setObject(index++, param);
        }
        return index;
    }

    private Hall map(ResultSet rs) throws SQLException {
        return new Hall(rs.getLong("id"), rs.getLong("location_id"), rs.getString("name"),
                rs.getString("description"), rs.getInt("area_sqm"), rs.getInt("capacity"),
                rs.getBigDecimal("price_per_hour"), rs.getBoolean("is_active"));
    }
}