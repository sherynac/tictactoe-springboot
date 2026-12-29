package com.svi.training.tictactoe.util;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public final class CsvUtils {
    private CsvUtils() {
    }

    public static String formatRecord(List<String> values) {
        return values.stream()
                .map(value -> value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")
                        ? "\"" + value.replace("\"", "\"\"") + "\"" : value)
                .collect(Collectors.joining(","));
    }

    public static List<String> parseRecord(String text) {
        List<String> values = new ArrayList<>();
        StringBuilder value = new StringBuilder();
        boolean quoted = false;
        boolean quoteClosed = false;
        for (int i = 0; i < text.length(); i++) {
            char character = text.charAt(i);
            if (quoted) {
                if (character == '"') {
                    if (i + 1 < text.length() && text.charAt(i + 1) == '"') {
                        value.append('"');
                        i++;
                    } else {
                        quoted = false;
                        quoteClosed = true;
                    }
                } else {
                    value.append(character);
                }
            } else if (character == ',') {
                values.add(value.toString());
                value.setLength(0);
                quoteClosed = false;
            } else if (character == '"' && value.isEmpty() && !quoteClosed) {
                quoted = true;
            } else if (character == '\r' || character == '\n') {
                String remainder = text.substring(i);
                if (!remainder.equals("\n") && !remainder.equals("\r\n") && !remainder.equals("\r")) {
                    throw new IllegalArgumentException("Expected one CSV record");
                }
                break;
            } else {
                if (quoteClosed || character == '"') {
                    throw new IllegalArgumentException("Invalid CSV quoting");
                }
                value.append(character);
            }
        }
        if (quoted) {
            throw new IllegalArgumentException("Unclosed CSV quote");
        }
        values.add(value.toString());
        return values;
    }
}
