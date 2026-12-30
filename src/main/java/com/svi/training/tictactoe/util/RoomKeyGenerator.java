package com.svi.training.tictactoe.util;

import java.util.Locale;
import java.util.UUID;

public class RoomKeyGenerator {

    private RoomKeyGenerator() {
    }

    public static String generate() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
    }

    /** Codes are typed/pasted by users, so lookups ignore surrounding spaces and case. */
    public static String normalize(String roomKey) {
        return roomKey.trim().toUpperCase(Locale.ROOT);
    }
}
