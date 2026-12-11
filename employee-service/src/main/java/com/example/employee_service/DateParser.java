package com.example.employee_service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class DateParser {
    private static final List<DateTimeFormatter> FORMATTERS = List.of(
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),
            DateTimeFormatter.ofPattern("yyyy/MM/dd"),
            DateTimeFormatter.ofPattern("dd.MM.yyyy"),
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("MM/dd/yyyy"),
            DateTimeFormatter.ofPattern("dd-MM-yyyy"),
            DateTimeFormatter.ISO_LOCAL_DATE_TIME
    );

    public static LocalDate parse(String raw) {
        String s = raw == null ? "" : raw.trim();
        if (s.isEmpty() || s.equalsIgnoreCase("NULL")) return null;
        for (DateTimeFormatter f : FORMATTERS) {
            try { return LocalDate.parse(s, f); }
            catch (DateTimeParseException ignored) { }
        }
        throw new IllegalArgumentException("Unsupported date format: " + raw);
    }
}