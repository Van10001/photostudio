package com.photostudio.web;

import com.photostudio.dto.ReportTable;
import com.photostudio.util.CsvWriter;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public final class CsvResponse {

    private CsvResponse() {
    }

    public static void write(HttpServletResponse response, ReportTable table) throws IOException {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("text/csv");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + table.fileName() + "\"");
        response.getWriter().write(CsvWriter.toCsv(table));
    }
}