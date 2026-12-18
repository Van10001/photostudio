package com.photostudio.web.servlet;

import com.photostudio.dto.RoleChangeRequest;
import com.photostudio.dto.UserDto;
import com.photostudio.service.UserService;
import com.photostudio.web.ApiServlet;
import com.photostudio.web.JsonResponse;
import com.photostudio.web.Sessions;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class UserServlet extends ApiServlet {

    private final UserService userService;

    public UserServlet(UserService userService) {
        this.userService = userService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        JsonResponse.write(response, HttpServletResponse.SC_OK, userService.getAll());
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        UserDto actor = Sessions.requireUser(request);
        long id = requirePathId(request);
        RoleChangeRequest body = JsonResponse.read(request, RoleChangeRequest.class);
        UserDto updated = userService.changeRole(id, body.role(), actor.id());
        JsonResponse.write(response, HttpServletResponse.SC_OK, updated);
    }
}