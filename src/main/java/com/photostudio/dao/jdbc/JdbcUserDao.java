package com.photostudio.dao.jdbc;

import com.photostudio.dao.UserDao;
import com.photostudio.model.Role;
import com.photostudio.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcUserDao implements UserDao {

    private static final String COLUMNS = "id, email, full_name, phone, password_salt, password_hash, role";

    private final ConnectionFactory connectionFactory;

    public JdbcUserDao(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    @Override
    public User create(User user) {
        String sql = "INSERT INTO users (email, full_name, phone, password_salt, password_hash, role) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, user.email());
            statement.setString(2, user.fullName());
            statement.setString(3, user.phone());
            statement.setString(4, user.passwordSalt());
            statement.setString(5, user.passwordHash());
            statement.setString(6, user.role().name());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return new User(keys.getLong(1), user.email(), user.fullName(), user.phone(),
                        user.passwordSalt(), user.passwordHash(), user.role());
            }
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось создать пользователя", e);
        }
    }

    @Override
    public Optional<User> findById(long id) {
        return findOne("SELECT " + COLUMNS + " FROM users WHERE id = ?", id);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return findOne("SELECT " + COLUMNS + " FROM users WHERE email = ?", email);
    }

    @Override
    public List<User> findAll() {
        String sql = "SELECT " + COLUMNS + " FROM users ORDER BY id";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            List<User> result = new ArrayList<>();
            while (rs.next()) {
                result.add(map(rs));
            }
            return result;
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось получить список пользователей", e);
        }
    }

    @Override
    public boolean updateRole(long id, Role role) {
        String sql = "UPDATE users SET role = ? WHERE id = ?";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, role.name());
            statement.setLong(2, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось изменить роль пользователя", e);
        }
    }

    private Optional<User> findOne(String sql, Object parameter) {
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, parameter);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось получить пользователя", e);
        }
    }

    private User map(ResultSet rs) throws SQLException {
        return new User(rs.getLong("id"), rs.getString("email"), rs.getString("full_name"),
                rs.getString("phone"), rs.getString("password_salt"), rs.getString("password_hash"),
                Role.valueOf(rs.getString("role")));
    }
}