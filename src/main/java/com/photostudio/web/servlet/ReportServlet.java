package com.photostudio.web.servlet;

import com.photostudio.dto.ReportTable;
import com.photostudio.exception.ValidationException;
import com.photostudio.service.ReportService;
import com.photostudio.web.ApiServlet;
import com.photostudio.web.CsvResponse;
import com.photostudio.web.JsonResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class ReportServlet extends ApiServlet {

    private final ReportService reportService;

    public ReportServlet(ReportService reportService) {
        this.reportService = reportService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String[] parts = pathParts(request);
        if (parts.length != 1) {
            notFound(response);
            return;
        }
        ReportTable table = switch (parts[0]) {
            case "revenue" -> reportService.revenue(intParam(request, "year"));
            case "utilization" -> reportService.utilization(
                    dateParam(request, "from"), dateParam(request, "to"));
            case "top-equipment" -> reportService.topEquipment(
                    dateParam(request, "from"), dateParam(request, "to"), intParam(request, "limit"));
            case "top-clients" -> reportService.topClients(
                    dateParam(request, "from"), dateParam(request, "to"),
                    intParam(request, "minBookings"), intParam(request, "limit"));
            default -> null;
        };
        if (table == null) {
            notFound(response);
            return;
        }
        String format = param(request, "format");
        if (format == null || format.equalsIgnoreCase("json")) {
            JsonResponse.write(response, HttpServletResponse.SC_OK, table);
        } else if (format.equalsIgnoreCase("csv")) {
            CsvResponse.write(response, table);
        } else {
            throw new ValidationException("Допустимые форматы: json, csv");
        }
    }
}