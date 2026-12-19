package com.photostudio.web;

import com.photostudio.exception.AppException;
import com.photostudio.model.Role;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.EnumSet;
import java.util.Set;

public class AccessFilter implements Filter {

    private static final Set<String> READ_METHODS = Set.of("GET", "HEAD", "OPTIONS");
    private static final Set<Role> ADMIN_ONLY = Set.of(Role.ADMIN);
    private static final Set<Role> STAFF = Set.of(Role.MANAGER, Role.ADMIN);
    private static final Set<Role> ANY_USER = EnumSet.allOf(Role.class);

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        Set<Role> required = requiredRoles(request.getServletPath(), request.getMethod());
        if (required != null) {
            try {
                Sessions.requireRole(request, required);
            } catch (AppException e) {
                ErrorHandler.handle(e, response);
                return;
            }
        }
        chain.doFilter(request, response);
    }

    /** null означает, что адрес публичный или права проверяет сам сервлет. */
    private static Set<Role> requiredRoles(String path, String method) {
        if (path.equals("/api/locations") || path.equals("/api/halls") || path.equals("/api/equipment")) {
            return READ_METHODS.contains(method) ? null : ADMIN_ONLY;
        }
        if (path.equals("/api/users")) {
            return ADMIN_ONLY;
        }
        if (path.equals("/api/reports")) {
            return STAFF;
        }
        if (path.equals("/api/bookings")) {
            return ANY_USER;
        }
        return null;
    }
}