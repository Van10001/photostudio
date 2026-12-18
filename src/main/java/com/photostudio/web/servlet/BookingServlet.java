package com.photostudio.web.servlet;

import com.photostudio.dto.BookingDto;
import com.photostudio.dto.BookingRequest;
import com.photostudio.dto.UserDto;
import com.photostudio.model.Role;
import com.photostudio.service.BookingService;
import com.photostudio.web.ApiServlet;
import com.photostudio.web.JsonResponse;
import com.photostudio.web.Sessions;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Set;

public class BookingServlet extends ApiServlet {

    private static final Set<Role> CLIENT_ONLY = Set.of(Role.CLIENT);

    private final BookingService bookingService;

    public BookingServlet(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String[] parts = pathParts(request);
        if (parts.length == 0) {
            UserDto user = Sessions.requireRole(request, CLIENT_ONLY);
            BookingDto created = bookingService.create(user, JsonResponse.read(request, BookingRequest.class));
            JsonResponse.write(response, HttpServletResponse.SC_CREATED, created);
        } else if (parts.length == 1 && parts[0].equals("quote")) {
            Sessions.requireRole(request, CLIENT_ONLY);
            JsonResponse.write(response, HttpServletResponse.SC_OK,
                    bookingService.quote(JsonResponse.read(request, BookingRequest.class)));
        } else {
            notFound(response);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String[] parts = pathParts(request);
        if (parts.length == 1) {
            UserDto user = Sessions.requireUser(request);
            JsonResponse.write(response, HttpServletResponse.SC_OK,
                    bookingService.get(parseId(parts[0]), user));
        } else {
            notFound(response);
        }
    }
}