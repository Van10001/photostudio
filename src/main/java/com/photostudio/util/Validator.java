package com.photostudio.util;

import com.photostudio.exception.ValidationException;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.regex.Pattern;

public final class Validator {

    /** Код страны 375 и ещё 9 цифр: код оператора или города плюс номер абонента. */
    private static final Pattern BELARUS_PHONE = Pattern.compile("^\\+?375\\d{9}$");
    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$");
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

    /** Необязательный белорусский номер; возвращает компактную форму +375XXXXXXXXX или null. */
    public static String optionalPhone(String value, String label) {
        String phone = optionalText(value, label, 25);
        if (phone == null) {
            return null;
        }
        // При вводе допустимы пробелы, скобки и дефисы, в БД хранится компактная форма
        String digits = phone.replaceAll("[ ()\\-]", "");
        if (!BELARUS_PHONE.matcher(digits).matches()) {
            throw new ValidationException("Поле «" + label
                    + "» должно быть белорусским номером в формате +375 29 123-45-67");
        }
        return digits.startsWith("+") ? digits : "+" + digits;
    }

    public static String requireEmail(String value, String label) {
        String email = requireText(value, label, 100).toLowerCase(Locale.ROOT);
        if (!EMAIL.matcher(email).matches()) {
            throw new ValidationException("Поле «" + label + "» должно быть корректным адресом почты");
        }
        return email;
    }

    public static String requirePassword(String value) {
        if (value == null || value.isEmpty()) {
            throw required("Пароль");
        }
        if (value.length() < 8 || value.length() > 100) {
            throw new ValidationException("Пароль должен содержать от 8 до 100 символов");
        }
        boolean hasLetter = value.chars().anyMatch(Character::isLetter);
        boolean hasDigit = value.chars().anyMatch(Character::isDigit);
        if (!hasLetter || !hasDigit) {
            throw new ValidationException("Пароль должен содержать хотя бы одну букву и одну цифру");
        }
        return value;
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
        return normalizeMoney(value, label);
    }

    public static BigDecimal requireNonNegativeMoney(BigDecimal value, String label) {
        if (value == null) {
            throw required(label);
        }
        if (value.signum() < 0) {
            throw new ValidationException("Поле «" + label + "» не может быть отрицательным");
        }
        return normalizeMoney(value, label);
    }

    private static BigDecimal normalizeMoney(BigDecimal value, String label) {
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