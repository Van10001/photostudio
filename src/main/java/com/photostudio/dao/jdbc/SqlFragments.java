package com.photostudio.dao.jdbc;

import com.photostudio.model.BookingStatus;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

final class SqlFragments {

    /** 'PENDING_PAYMENT', 'CONFIRMED': собирается из enum, это константа, а не пользовательский ввод. */
    static final String ACTIVE_BOOKING_STATUSES = Arrays.stream(BookingStatus.values())
            .filter(BookingStatus::blocksSchedule)
            .map(status -> "'" + status.name() + "'")
            .collect(Collectors.joining(", "));

    /** Условие WHERE (с ведущим пробелом или пустое) и параметры для него по порядку. */
    record Where(String sql, List<Object> params) {
    }

    private SqlFragments() {
    }

    /** Экранирует спецсимволы LIKE, чтобы «%» и «_» в запросе искались как обычные символы. */
    static String escapeLike(String text) {
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    /** Проставляет параметры по порядку, возвращает индекс следующего свободного параметра. */
    static int bind(PreparedStatement statement, List<Object> params) throws SQLException {
        int index = 1;
        for (Object param : params) {
            statement.setObject(index++, param);
        }
        return index;
    }
}