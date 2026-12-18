package com.photostudio.web.servlet;

import com.photostudio.dto.HallDto;
import com.photostudio.dto.HallFilter;
import com.photostudio.dto.HallSort;
import com.photostudio.dto.SortOrder;
import com.photostudio.service.BookingService;
import com.photostudio.service.HallService;
import com.photostudio.web.ApiServlet;
import com.photostudio.web.JsonResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class HallServlet extends ApiServlet {

    private final HallService hallService;
    private final BookingService bookingService;

    public HallServlet(HallService hallService, BookingService bookingService) {
        this.hallService = hallService;
        this.bookingService = bookingService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String[] parts = pathParts(request);
        Object body;
        if (parts.length == 0) {
            body = hallService.search(readFilter(request));
        } else if (parts.length == 1) {
            body = hallService.get(parseId(parts[0]));
        } else if (parts.length == 2 && parts[1].equals("availability")) {
            body = bookingService.getAvailability(parseId(parts[0]),
                    dateParam(request, "from"), dateParam(request, "to"));
        } else {
            notFound(response);
            return;
        }
        JsonResponse.write(response, HttpServletResponse.SC_OK, body);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HallDto created = hallService.create(JsonResponse.read(request, HallDto.class));
        JsonResponse.write(response, HttpServletResponse.SC_CREATED, created);
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        long id = requirePathId(request);
        HallDto updated = hallService.update(id, JsonResponse.read(request, HallDto.class));
        JsonResponse.write(response, HttpServletResponse.SC_OK, updated);
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) {
        hallService.delete(requirePathId(request));
        JsonResponse.noContent(response);
    }

    private static HallFilter readFilter(HttpServletRequest request) {
        return new HallFilter(
                param(request, "q"),
                longParam(request, "locationId"),
                intParam(request, "minCapacity"),
                decimalParam(request, "maxPrice"),
                boolParam(request, "activeOnly", true),
                enumParam(request, "sort", HallSort.class),
                enumParam(request, "order", SortOrder.class),
                intParam(request, "page", 1),
                intParam(request, "size", 20));
    }
}