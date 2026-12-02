package app.rental.classroom.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public final class DateTimeUtil {

    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private DateTimeUtil() {}

    public static LocalDateTime parse(String value) {
        try {
            return LocalDateTime.parse(value, FORMAT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Use date format yyyy-MM-dd HH:mm");
        }
    }

    public static String format(LocalDateTime date) {
        return date.format(FORMAT);
    }
}