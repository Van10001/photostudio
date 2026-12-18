package com.photostudio.app;

import com.photostudio.exception.ConfigurationException;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Properties;

public final class AppConfig {

    private final Properties properties;

    private AppConfig(Properties properties) {
        this.properties = properties;
    }

    public static AppConfig load() {
        try (InputStream in = AppConfig.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in == null) {
                throw new ConfigurationException(
                        "Файл config.properties не найден. Скопируйте config.properties.example "
                                + "в config.properties и укажите параметры БД");
            }
            Properties properties = new Properties();
            properties.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            return new AppConfig(properties);
        } catch (IOException e) {
            throw new ConfigurationException("Не удалось прочитать config.properties", e);
        }
    }

    public String get(String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new ConfigurationException("В config.properties не задан параметр: " + key);
        }
        return value.trim();
    }

    public int getInt(String key) {
        String value = get(key);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new ConfigurationException("Параметр " + key + " должен быть числом: " + value, e);
        }
    }

    public LocalTime getTime(String key) {
        String value = get(key);
        try {
            return LocalTime.parse(value);
        } catch (DateTimeParseException e) {
            throw new ConfigurationException("Параметр " + key + " должен быть временем ЧЧ:ММ: " + value, e);
        }
    }
}