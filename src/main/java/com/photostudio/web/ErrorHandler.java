package com.photostudio.web;

import com.photostudio.exception.*;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class ErrorHandler {

    private static final Logger LOG = Logger.getLogger(ErrorHandler.class.getName());

    private ErrorHandler() {
    }

    public static void handle(AppException e, HttpServletResponse response) throws IOException {
        switch (e) {
            case ValidationException v ->
                    write(response, HttpServletResponse.SC_BAD_REQUEST, "VALIDATION_ERROR", v.getMessage());
            case EntityNotFoundException n ->
                    write(response, HttpServletResponse.SC_NOT_FOUND, "NOT_FOUND", n.getMessage());
            case ConflictException c ->
                    write(response, HttpServletResponse.SC_CONFLICT, "CONFLICT", c.getMessage());
            case UnauthorizedException u ->
                    write(response, HttpServletResponse.SC_UNAUTHORIZED, "UNAUTHORIZED", u.getMessage());
            case ForbiddenException f ->
                    write(response, HttpServletResponse.SC_FORBIDDEN, "FORBIDDEN", f.getMessage());
            default -> {
                LOG.log(Level.SEVERE, "Внутренняя ошибка приложения", e);
                write(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "INTERNAL_ERROR", "Внутренняя ошибка сервера");
            }
        }
    }

    public static void write(HttpServletResponse response, int status, String code, String message)
            throws IOException {
        Map<String, String> body = new LinkedHashMap<>();
        body.put("error", code);
        body.put("message", message);
        JsonResponse.write(response, status, body);
    }
}