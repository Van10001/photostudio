package com.photostudio.web.servlet;

import com.photostudio.dto.LoginRequest;
import com.photostudio.dto.RegisterRequest;
import com.photostudio.dto.UserDto;
import com.photostudio.service.AuthService;
import com.photostudio.web.ApiServlet;
import com.photostudio.web.ErrorHandler;
import com.photostudio.web.JsonResponse;
import com.photostudio.web.Sessions;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class AuthServlet extends ApiServlet {

    private final AuthService authService;

    public AuthServlet(AuthService authService) {
        this.authService = authService;
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String action = (request.getPathInfo() == null) ? "" : request.getPathInfo();
        switch (action) {
            case "/register" -> {
                UserDto user = authService.register(JsonResponse.read(request, RegisterRequest.class));
                Sessions.login(request, user);
                JsonResponse.write(response, HttpServletResponse.SC_CREATED, user);
            }
            case "/login" -> {
                UserDto user = authService.login(JsonResponse.read(request, LoginRequest.class));
                Sessions.login(request, user);
                JsonResponse.write(response, HttpServletResponse.SC_OK, user);
            }
            case "/logout" -> {
                Sessions.logout(request);
                JsonResponse.noContent(response);
            }
            default -> ErrorHandler.write(response, HttpServletResponse.SC_NOT_FOUND,
                    "NOT_FOUND", "Неизвестная операция");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if ("/me".equals(request.getPathInfo())) {
            JsonResponse.write(response, HttpServletResponse.SC_OK, Sessions.requireUser(request));
        } else {
            ErrorHandler.write(response, HttpServletResponse.SC_NOT_FOUND, "NOT_FOUND", "Неизвестная операция");
        }
    }
}