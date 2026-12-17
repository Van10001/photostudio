package com.photostudio.web.servlet;

import com.photostudio.dto.LocationDto;
import com.photostudio.service.LocationService;
import com.photostudio.web.ApiServlet;
import com.photostudio.web.JsonResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class LocationServlet extends ApiServlet {

    private final LocationService locationService;

    public LocationServlet(LocationService locationService) {
        this.locationService = locationService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long id = pathId(request);
        Object body = (id == null) ? locationService.getAll() : locationService.get(id);
        JsonResponse.write(response, HttpServletResponse.SC_OK, body);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        LocationDto created = locationService.create(JsonResponse.read(request, LocationDto.class));
        JsonResponse.write(response, HttpServletResponse.SC_CREATED, created);
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        long id = requirePathId(request);
        LocationDto updated = locationService.update(id, JsonResponse.read(request, LocationDto.class));
        JsonResponse.write(response, HttpServletResponse.SC_OK, updated);
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) {
        locationService.delete(requirePathId(request));
        JsonResponse.noContent(response);
    }
}