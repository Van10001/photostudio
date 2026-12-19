package com.photostudio.dto;

import java.util.Arrays;
import java.util.List;

/**
 * Таблица отчёта: заголовок, строки-пояснения (период, клиент и т. п.), колонки и данные.
 * Ячейки хранятся как объекты (числа остаются числами), поэтому в JSON они приходят числами,
 * а в CSV форматируются под русскую локаль Excel.
 */
public record ReportTable(String fileName, String title, List<List<Object>> preamble,
                          List<String> columns, List<List<Object>> rows) {

    public static List<Object> row(Object... cells) {
        return Arrays.asList(cells);
    }
}