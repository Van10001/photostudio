package com.photostudio.app;

import com.photostudio.dao.jdbc.ConnectionFactory;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.util.logging.Level;
import java.util.logging.Logger;

@WebListener
public class AppContext implements ServletContextListener {

    private static final Logger LOG = Logger.getLogger(AppContext.class.getName());

    @Override
    public void contextInitialized(ServletContextEvent event) {
        try {
            AppConfig config = AppConfig.load();
            ConnectionFactory connectionFactory = new ConnectionFactory(
                    config.get("db.url"), config.get("db.user"), config.get("db.password"));
            connectionFactory.checkConnection();
            LOG.info("Приложение фотостудии запущено");
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Ошибка запуска приложения", e);
            throw e;
        }
    }
}