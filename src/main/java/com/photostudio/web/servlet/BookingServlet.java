package com.photostudio.web.servlet;

import com.photostudio.dto.BookingDto;
import com.photostudio.dto.BookingFilter;
import com.photostudio.dto.BookingRequest;
import com.photostudio.dto.BookingSort;
import com.photostudio.dto.SortOrder;
import com.photostudio.dto.UserDto;
import com.photostudio.model.BookingStatus;
import com.photostudio.model.Role;
import com.photostudio.service.BookingService;
import com.photostudio.web.ApiServlet;
import com.photostudio.web.CsvResponse;
import com.photostudio.web.JsonResponse;
import com.photostudio.web.Sessions;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Set;

public class BookingServlet extends ApiServlet {

    private static final Set<Role> CLIENT_ONLY = Set.of(Role.CLIENT);
    private static final Set<Role> STAFF = Set.of(Role.MANAGER, Role.ADMIN);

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
        } else if (parts.length == 2) {
            changeStatus(request, response, parseId(parts[0]), parts[1]);
        } else {
            notFound(response);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String[] parts = pathParts(request);
        Object body;
        if (parts.length == 0) {
            Sessions.requireRole(request, STAFF);
            body = bookingService.searchAll(readFilter(request));
        } else if (parts.length == 1 && parts[0].equals("my")) {
            UserDto user = Sessions.requireUser(request);
            body = bookingService.searchMine(user, readFilter(request));
        } else if (parts.length == 1) {
            UserDto user = Sessions.requireUser(request);
            body = bookingService.get(parseId(parts[0]), user);
        } else if (parts.length == 2 && parts[1].equals("receipt")) {
            UserDto user = Sessions.requireUser(request);
            CsvResponse.write(response, bookingService.receipt(parseId(parts[0]), user));
            return;
        } else {
            notFound(response);
            return;
        }
        JsonResponse.write(response, HttpServletResponse.SC_OK, body);
    }

    private void changeStatus(HttpServletRequest request, HttpServletResponse response, long id, String action)
            throws IOException {
        switch (action) {
            case "pay" -> {
                UserDto user = Sessions.requireRole(request, CLIENT_ONLY);
                JsonResponse.write(response, HttpServletResponse.SC_OK, bookingService.pay(id, user));
            }
            case "cancel" -> {
                UserDto user = Sessions.requireUser(request);
                JsonResponse.write(response, HttpServletResponse.SC_OK, bookingService.cancel(id, user));
            }
            case "complete" -> {
                UserDto user = Sessions.requireRole(request, STAFF);
                JsonResponse.write(response, HttpServletResponse.SC_OK, bookingService.complete(id, user));
            }
            default -> notFound(response);
        }
    }

    private static BookingFilter readFilter(HttpServletRequest request) {
        return new BookingFilter(
                longParam(request, "userId"),
                enumParam(request, "status", BookingStatus.class),
                longParam(request, "hallId"),
                dateParam(request, "from"),
                dateParam(request, "to"),
                param(request, "q"),
                enumParam(request, "sort", BookingSort.class),
                enumParam(request, "order", SortOrder.class),
                intParam(request, "page", 1),
                intParam(request, "size", 20));
    }
}