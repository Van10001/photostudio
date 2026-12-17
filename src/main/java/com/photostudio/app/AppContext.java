package com.photostudio.app;

import com.photostudio.dao.HallDao;
import com.photostudio.dao.LocationDao;
import com.photostudio.dao.jdbc.ConnectionFactory;
import com.photostudio.dao.jdbc.JdbcHallDao;
import com.photostudio.dao.jdbc.JdbcLocationDao;
import com.photostudio.service.HallService;
import com.photostudio.service.LocationService;
import com.photostudio.service.impl.HallServiceImpl;
import com.photostudio.service.impl.LocationServiceImpl;
import com.photostudio.web.servlet.HallServlet;
import com.photostudio.web.servlet.LocationServlet;
import jakarta.servlet.Servlet;
import jakarta.servlet.ServletContext;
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

            // DAO
            LocationDao locationDao = new JdbcLocationDao(connectionFactory);
            HallDao hallDao = new JdbcHallDao(connectionFactory);

            // Сервисы
            LocationService locationService = new LocationServiceImpl(locationDao);
            HallService hallService = new HallServiceImpl(hallDao, locationDao);

            // Сервлеты
            ServletContext context = event.getServletContext();
            register(context, "locations", new LocationServlet(locationService), "/api/locations/*");
            register(context, "halls", new HallServlet(hallService), "/api/halls/*");

            LOG.info("Приложение фотостудии запущено");
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Ошибка запуска приложения", e);
            throw e;
        }
    }

    private static void register(ServletContext context, String name, Servlet servlet, String mapping) {
        context.addServlet(name, servlet).addMapping(mapping);
    }
}