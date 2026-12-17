package com.photostudio.dao.jdbc;

import com.photostudio.dao.LocationDao;
import com.photostudio.model.Location;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcLocationDao implements LocationDao {

    private static final String COLUMNS = "id, name, address, phone";

    private final ConnectionFactory connectionFactory;

    public JdbcLocationDao(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    @Override
    public Location create(Location location) {
        String sql = "INSERT INTO locations (name, address, phone) VALUES (?, ?, ?)";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, location.name());
            statement.setString(2, location.address());
            statement.setString(3, location.phone());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return new Location(keys.getLong(1), location.name(), location.address(), location.phone());
            }
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось создать локацию", e);
        }
    }

    @Override
    public Optional<Location> findById(long id) {
        String sql = "SELECT " + COLUMNS + " FROM locations WHERE id = ?";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось получить локацию", e);
        }
    }

    @Override
    public List<Location> findAll() {
        String sql = "SELECT " + COLUMNS + " FROM locations ORDER BY name";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            List<Location> result = new ArrayList<>();
            while (rs.next()) {
                result.add(map(rs));
            }
            return result;
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось получить список локаций", e);
        }
    }

    @Override
    public boolean update(Location location) {
        String sql = "UPDATE locations SET name = ?, address = ?, phone = ? WHERE id = ?";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, location.name());
            statement.setString(2, location.address());
            statement.setString(3, location.phone());
            statement.setLong(4, location.id());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось обновить локацию", e);
        }
    }

    @Override
    public boolean delete(long id) {
        String sql = "DELETE FROM locations WHERE id = ?";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось удалить локацию", e);
        }
    }

    private Location map(ResultSet rs) throws SQLException {
        return new Location(rs.getLong("id"), rs.getString("name"),
                rs.getString("address"), rs.getString("phone"));
    }
}