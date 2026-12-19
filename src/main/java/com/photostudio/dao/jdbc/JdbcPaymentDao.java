package com.photostudio.dao.jdbc;

import com.photostudio.dao.PaymentDao;
import com.photostudio.model.Payment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class JdbcPaymentDao implements PaymentDao {

    private final ConnectionFactory connectionFactory;

    public JdbcPaymentDao(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    @Override
    public List<Payment> findByBookingId(long bookingId) {
        String sql = "SELECT id, booking_id, amount, paid_at FROM payments WHERE booking_id = ? ORDER BY paid_at, id";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, bookingId);
            try (ResultSet rs = statement.executeQuery()) {
                List<Payment> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(new Payment(rs.getLong("id"), rs.getLong("booking_id"),
                            rs.getBigDecimal("amount"), rs.getObject("paid_at", LocalDateTime.class)));
                }
                return result;
            }
        } catch (SQLException e) {
            throw SqlErrors.translate("Не удалось получить платежи брони", e);
        }
    }
}