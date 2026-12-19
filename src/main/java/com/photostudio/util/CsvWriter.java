package com.photostudio.util;

import com.photostudio.dto.ReportTable;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public final class CsvWriter {

    private static final char DELIMITER = ';';
    private static final String LINE_END = "\r\n";
    /** Метка порядка байтов: без неё Excel откроет UTF-8 файл с «кракозябрами». */
    private static final String BOM = "\uFEFF";

    private CsvWriter() {
    }

    public static String toCsv(ReportTable table) {
        StringBuilder out = new StringBuilder(BOM);
        appendRow(out, List.of(table.title()));
        for (List<Object> row : table.preamble()) {
            appendRow(out, row);
        }
        appendRow(out, List.of());
        appendRow(out, new ArrayList<Object>(table.columns()));
        for (List<Object> row : table.rows()) {
            appendRow(out, row);
        }
        return out.toString();
    }

    private static void appendRow(StringBuilder out, List<?> cells) {
        for (int i = 0; i < cells.size(); i++) {
            if (i > 0) {
                out.append(DELIMITER);
            }
            out.append(formatCell(cells.get(i)));
        }
        out.append(LINE_END);
    }

    private static String formatCell(Object value) {
        if (value == null) {
            return "";
        }
        if (value instanceof BigDecimal number) {
            // Десятичная запятая: так числа распознаёт Excel с русской локалью
            return number.toPlainString().replace('.', ',');
        }
        if (value instanceof Number number) {
            return number.toString();
        }
        return escapeText(value.toString());
    }

    private static String escapeText(String text) {
        String safe = text;
        // Защита от CSV-инъекции: ячейка, начинающаяся с = + - @, в Excel выполнилась бы как формула
        if (!safe.isEmpty() && "=+-@\t\r".indexOf(safe.charAt(0)) >= 0) {
            safe = "'" + safe;
        }
        if (safe.indexOf(DELIMITER) >= 0 || safe.indexOf('"') >= 0
                || safe.indexOf('\n') >= 0 || safe.indexOf('\r') >= 0) {
            safe = '"' + safe.replace("\"", "\"\"") + '"';
        }
        return safe;
    }
}