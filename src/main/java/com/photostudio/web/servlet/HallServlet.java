package com.photostudio.web.servlet;

import com.photostudio.dto.HallDto;
import com.photostudio.dto.HallFilter;
import com.photostudio.dto.HallSort;
import com.photostudio.dto.SortOrder;
import com.photostudio.service.HallService;
import com.photostudio.web.ApiServlet;
import com.photostudio.web.JsonResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class HallServlet extends ApiServlet {

    private final HallService hallService;

    public HallServlet(HallService hallService) {
        this.hallService = hallService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long id = pathId(request);
        Object body = (id == null) ? hallService.search(readFilter(request)) : hallService.get(id);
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