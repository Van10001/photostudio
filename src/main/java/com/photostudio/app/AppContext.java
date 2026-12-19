package com.photostudio.app;

import com.photostudio.dao.BookingDao;
import com.photostudio.dao.EquipmentDao;
import com.photostudio.dao.HallDao;
import com.photostudio.dao.LocationDao;
import com.photostudio.dao.UserDao;
import com.photostudio.dao.jdbc.ConnectionFactory;
import com.photostudio.dao.jdbc.JdbcBookingDao;
import com.photostudio.dao.jdbc.JdbcEquipmentDao;
import com.photostudio.dao.jdbc.JdbcHallDao;
import com.photostudio.dao.jdbc.JdbcLocationDao;
import com.photostudio.dao.jdbc.JdbcUserDao;
import com.photostudio.service.AuthService;
import com.photostudio.service.BookingService;
import com.photostudio.service.BookingSettings;
import com.photostudio.service.EquipmentService;
import com.photostudio.service.HallService;
import com.photostudio.service.LocationService;
import com.photostudio.service.UserService;
import com.photostudio.service.impl.AuthServiceImpl;
import com.photostudio.service.impl.BookingServiceImpl;
import com.photostudio.service.impl.EquipmentServiceImpl;
import com.photostudio.service.impl.HallServiceImpl;
import com.photostudio.service.impl.LocationServiceImpl;
import com.photostudio.service.impl.UserServiceImpl;
import com.photostudio.web.AccessFilter;
import com.photostudio.web.servlet.AuthServlet;
import com.photostudio.web.servlet.BookingServlet;
import com.photostudio.web.servlet.EquipmentServlet;
import com.photostudio.web.servlet.HallServlet;
import com.photostudio.web.servlet.LocationServlet;
import com.photostudio.web.servlet.UserServlet;
import jakarta.servlet.Servlet;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import com.photostudio.dao.PaymentDao;
import com.photostudio.dao.jdbc.JdbcPaymentDao;
import java.util.logging.Level;
import java.util.logging.Logger;
import com.photostudio.dao.ReportDao;
import com.photostudio.dao.jdbc.JdbcReportDao;
import com.photostudio.service.ReportService;
import com.photostudio.service.impl.ReportServiceImpl;
import com.photostudio.web.servlet.ReportServlet;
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
            BookingSettings settings = new BookingSettings(config.getInt("booking.prepayment.percent"),
                    config.getTime("booking.work.start"), config.getTime("booking.work.end"));

            // DAO
            LocationDao locationDao = new JdbcLocationDao(connectionFactory);
            HallDao hallDao = new JdbcHallDao(connectionFactory);
            UserDao userDao = new JdbcUserDao(connectionFactory);
            EquipmentDao equipmentDao = new JdbcEquipmentDao(connectionFactory);
            BookingDao bookingDao = new JdbcBookingDao(connectionFactory);
            PaymentDao paymentDao = new JdbcPaymentDao(connectionFactory);
            ReportDao reportDao = new JdbcReportDao(connectionFactory);

            // Сервисы
            LocationService locationService = new LocationServiceImpl(locationDao);
            HallService hallService = new HallServiceImpl(hallDao, locationDao);
            AuthService authService = new AuthServiceImpl(userDao);
            UserService userService = new UserServiceImpl(userDao);
            EquipmentService equipmentService = new EquipmentServiceImpl(equipmentDao, locationDao);
            BookingService bookingService = new BookingServiceImpl(bookingDao, hallDao, equipmentDao, paymentDao, settings);
            ReportService reportService = new ReportServiceImpl(reportDao, settings);

            // Фильтр доступа и сервлеты
            ServletContext context = event.getServletContext();
            context.addFilter("accessFilter", new AccessFilter())
                    .addMappingForUrlPatterns(null, false, "/api/*");
            register(context, "auth", new AuthServlet(authService), "/api/auth/*");
            register(context, "users", new UserServlet(userService), "/api/users/*");
            register(context, "locations", new LocationServlet(locationService), "/api/locations/*");
            register(context, "halls", new HallServlet(hallService, bookingService), "/api/halls/*");
            register(context, "equipment", new EquipmentServlet(equipmentService), "/api/equipment/*");
            register(context, "bookings", new BookingServlet(bookingService), "/api/bookings/*");
            register(context, "reports", new ReportServlet(reportService), "/api/reports/*");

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