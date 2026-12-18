package com.photostudio.web;

import com.photostudio.exception.AppException;
import com.photostudio.exception.ValidationException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

public abstract class ApiServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(ApiServlet.class.getName());

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        try {
            super.service(request, response);
        } catch (AppException e) {
            ErrorHandler.handle(e, response);
        } catch (RuntimeException e) {
            // Граница приложения: ошибка логируется и превращается в ответ 500, а не глотается
            LOG.log(Level.SEVERE, "Необработанная ошибка: " + request.getRequestURI(), e);
            ErrorHandler.write(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "INTERNAL_ERROR", "Внутренняя ошибка сервера");
        }
    }

    /** Идентификатор из пути /api/xxx/{id}; null, если пути нет. */
    protected static Long pathId(HttpServletRequest request) {
        String info = request.getPathInfo();
        if (info == null || info.equals("/")) {
            return null;
        }
        try {
            return Long.parseLong(info.substring(1));
        } catch (NumberFormatException e) {
            throw new ValidationException("Некорректный идентификатор в адресе запроса");
        }
    }

    protected static long requirePathId(HttpServletRequest request) {
        Long id = pathId(request);
        if (id == null) {
            throw new ValidationException("Не указан идентификатор в адресе запроса");
        }
        return id;
    }

    protected static String param(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    protected static Long longParam(HttpServletRequest request, String name) {
        String value = param(request, name);
        try {
            return value == null ? null : Long.valueOf(value);
        } catch (NumberFormatException e) {
            throw invalidParam(name);
        }
    }

    protected static Integer intParam(HttpServletRequest request, String name) {
        String value = param(request, name);
        try {
            return value == null ? null : Integer.valueOf(value);
        } catch (NumberFormatException e) {
            throw invalidParam(name);
        }
    }

    protected static int intParam(HttpServletRequest request, String name, int defaultValue) {
        Integer value = intParam(request, name);
        return value == null ? defaultValue : value;
    }

    protected static BigDecimal decimalParam(HttpServletRequest request, String name) {
        String value = param(request, name);
        try {
            return value == null ? null : new BigDecimal(value);
        } catch (NumberFormatException e) {
            throw invalidParam(name);
        }
    }

    protected static boolean boolParam(HttpServletRequest request, String name, boolean defaultValue) {
        String value = param(request, name);
        if (value == null) {
            return defaultValue;
        }
        if (value.equalsIgnoreCase("true")) {
            return true;
        }
        if (value.equalsIgnoreCase("false")) {
            return false;
        }
        throw invalidParam(name);
    }

    protected static <E extends Enum<E>> E enumParam(HttpServletRequest request, String name, Class<E> type) {
        String value = param(request, name);
        try {
            return value == null ? null : Enum.valueOf(type, value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw invalidParam(name);
        }
    }

    private static ValidationException invalidParam(String name) {
        return new ValidationException("Недопустимое значение параметра «" + name + "»");
    }

    /** Сегменты пути после имени сервлета: /1/availability → ["1", "availability"]. */
    protected static String[] pathParts(HttpServletRequest request) {
        String info = request.getPathInfo();
        if (info == null || info.equals("/")) {
            return new String[0];
        }
        return info.substring(1).split("/");
    }

    protected static long parseId(String text) {
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException e) {
            throw new ValidationException("Некорректный идентификатор в адресе запроса");
        }
    }

    protected static LocalDate dateParam(HttpServletRequest request, String name) {
        String value = param(request, name);
        try {
            return value == null ? null : LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            throw invalidParam(name);
        }
    }

    protected static LocalDateTime dateTimeParam(HttpServletRequest request, String name) {
        String value = param(request, name);
        try {
            return value == null ? null : LocalDateTime.parse(value);
        } catch (DateTimeParseException e) {
            throw invalidParam(name);
        }
    }

    protected static void notFound(HttpServletResponse response) throws IOException {
        ErrorHandler.write(response, HttpServletResponse.SC_NOT_FOUND, "NOT_FOUND", "Неизвестный адрес");
    }
}