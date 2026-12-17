package com.photostudio.util;

import com.photostudio.exception.ValidationException;

import java.math.BigDecimal;
import java.util.regex.Pattern;

public final class Validator {

    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9 ()\\-]{7,20}$");
    private static final BigDecimal MAX_MONEY = new BigDecimal("99999999.99");

    private Validator() {
    }

    public static String requireText(String value, String label, int maxLength) {
        if (value == null || value.isBlank()) {
            throw required(label);
        }
        return checkLength(value.trim(), label, maxLength);
    }

    public static String optionalText(String value, String label, int maxLength) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return checkLength(value.trim(), label, maxLength);
    }

    public static String optionalPhone(String value, String label) {
        String phone = optionalText(value, label, 20);
        if (phone != null && !PHONE.matcher(phone).matches()) {
            throw new ValidationException("Поле «" + label + "» должно быть телефоном, например +7 900 123-45-67");
        }
        return phone;
    }

    public static long requireId(Long value, String label) {
        if (value == null) {
            throw required(label);
        }
        if (value <= 0) {
            throw new ValidationException("Поле «" + label + "» содержит некорректный идентификатор");
        }
        return value;
    }

    public static int requireInRange(Integer value, String label, int min, int max) {
        if (value == null) {
            throw required(label);
        }
        if (value < min || value > max) {
            throw new ValidationException("Поле «" + label + "» должно быть от " + min + " до " + max);
        }
        return value;
    }

    public static BigDecimal requirePositiveMoney(BigDecimal value, String label) {
        if (value == null) {
            throw required(label);
        }
        if (value.signum() <= 0) {
            throw new ValidationException("Поле «" + label + "» должно быть больше нуля");
        }
        if (value.stripTrailingZeros().scale() > 2) {
            throw new ValidationException("Поле «" + label + "»: не более двух знаков после запятой");
        }
        if (value.compareTo(MAX_MONEY) > 0) {
            throw new ValidationException("Поле «" + label + "» слишком велико");
        }
        return value.setScale(2);
    }

    private static String checkLength(String value, String label, int maxLength) {
        if (value.length() > maxLength) {
            throw new ValidationException("Поле «" + label + "» не должно быть длиннее " + maxLength + " символов");
        }
        return value;
    }

    private static ValidationException required(String label) {
        return new ValidationException("Поле «" + label + "» обязательно для заполнения");
    }
}