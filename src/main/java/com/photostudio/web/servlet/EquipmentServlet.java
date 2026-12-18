package com.photostudio.web.servlet;

import com.photostudio.dto.EquipmentDto;
import com.photostudio.service.EquipmentService;
import com.photostudio.web.ApiServlet;
import com.photostudio.web.JsonResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class EquipmentServlet extends ApiServlet {

    private final EquipmentService equipmentService;

    public EquipmentServlet(EquipmentService equipmentService) {
        this.equipmentService = equipmentService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String[] parts = pathParts(request);
        Object body;
        if (parts.length == 0) {
            body = equipmentService.getAll(longParam(request, "locationId"),
                    boolParam(request, "activeOnly", true));
        } else if (parts.length == 1 && parts[0].equals("available")) {
            body = equipmentService.getAvailable(longParam(request, "locationId"),
                    dateTimeParam(request, "start"), dateTimeParam(request, "end"));
        } else if (parts.length == 1) {
            body = equipmentService.get(parseId(parts[0]));
        } else {
            notFound(response);
            return;
        }
        JsonResponse.write(response, HttpServletResponse.SC_OK, body);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        EquipmentDto created = equipmentService.create(JsonResponse.read(request, EquipmentDto.class));
        JsonResponse.write(response, HttpServletResponse.SC_CREATED, created);
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        long id = requirePathId(request);
        EquipmentDto updated = equipmentService.update(id, JsonResponse.read(request, EquipmentDto.class));
        JsonResponse.write(response, HttpServletResponse.SC_OK, updated);
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) {
        equipmentService.delete(requirePathId(request));
        JsonResponse.noContent(response);
    }
}