package com.photostudio.web;

import com.photostudio.dto.UserDto;
import com.photostudio.exception.ForbiddenException;
import com.photostudio.exception.UnauthorizedException;
import com.photostudio.model.Role;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.util.Set;

public final class Sessions {

    private static final String USER_ATTRIBUTE = "currentUser";
    private static final int TIMEOUT_SECONDS = 30 * 60;

    private Sessions() {
    }

    public static void login(HttpServletRequest request, UserDto user) {
        // Старая сессия уничтожается, чтобы нельзя было подсунуть заранее известный идентификатор
        HttpSession old = request.getSession(false);
        if (old != null) {
            old.invalidate();
        }
        HttpSession session = request.getSession(true);
        session.setMaxInactiveInterval(TIMEOUT_SECONDS);
        session.setAttribute(USER_ATTRIBUTE, user);
    }

    public static void logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    public static UserDto requireUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Object attribute = (session == null) ? null : session.getAttribute(USER_ATTRIBUTE);
        if (attribute instanceof UserDto user) {
            return user;
        }
        throw new UnauthorizedException("Требуется вход в систему");
    }

    public static UserDto requireRole(HttpServletRequest request, Set<Role> allowed) {
        UserDto user = requireUser(request);
        if (!allowed.contains(user.role())) {
            throw new ForbiddenException("Недостаточно прав для этой операции");
        }
        return user;
    }
}