package com.photostudio.web;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import com.photostudio.exception.ValidationException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

public final class JsonResponse {

    private static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class,
                    (JsonSerializer<LocalDateTime>) (value, type, context) -> new JsonPrimitive(value.toString()))
            .registerTypeAdapter(LocalDateTime.class,
                    (JsonDeserializer<LocalDateTime>) JsonResponse::parseDateTime)
            .create();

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
            throw new ValidationException(
                    "Некорректный JSON в теле запроса или неверный формат даты (ожидается 2027-01-12T10:00)");
        }
    }

    private static LocalDateTime parseDateTime(JsonElement json, Type type, JsonDeserializationContext context) {
        try {
            return LocalDateTime.parse(json.getAsString());
        } catch (DateTimeParseException | UnsupportedOperationException | IllegalStateException e) {
            throw new JsonParseException("Некорректная дата и время", e);
        }
    }
}