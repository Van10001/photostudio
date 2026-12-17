package com.photostudio.web;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.photostudio.exception.ValidationException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;

public final class JsonResponse {

    private static final Gson GSON = new Gson();

    private JsonResponse() {
    }

    public static void write(HttpServletResponse response, int status, Object body) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(GSON.toJson(body));
    }

    public static void noContent(HttpServletResponse response) {
        response.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    public static <T> T read(HttpServletRequest request, Class<T> type) throws IOException {
        try (BufferedReader reader = request.getReader()) {
            T body = GSON.fromJson(reader, type);
            if (body == null) {
                throw new ValidationException("Тело запроса пустое");
            }
            return body;
        } catch (JsonParseException e) {
            throw new ValidationException("Некорректный JSON в теле запроса");
        }
    }
}