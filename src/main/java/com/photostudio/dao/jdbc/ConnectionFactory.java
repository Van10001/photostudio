package com.photostudio.dao.jdbc;

import com.photostudio.exception.ConfigurationException;
import com.photostudio.exception.DataAccessException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Logger;

public class ConnectionFactory {

    private static final Logger LOG = Logger.getLogger(ConnectionFactory.class.getName());

    private final String url;
    private final String user;
    private final String password;

    public ConnectionFactory(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
        try {
            // Явная загрузка драйвера: внутри Tomcat это надёжнее автоопределения
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ConfigurationException("JDBC-драйвер MySQL не найден в classpath", e);
        }
    }

    /** Новое соединение на каждую операцию; закрывает вызывающий код через try-with-resources. */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public void checkConnection() {
        try (Connection connection = getConnection()) {
            LOG.info("Подключение к БД успешно, версия сервера: "
                    + connection.getMetaData().getDatabaseProductVersion());
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось подключиться к БД: " + e.getMessage(), e);
        }
    }
}