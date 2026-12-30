package com.svi.training.tictactoe.util;

import java.util.List;

/** Board string ({@code -} = empty cell) conversions shared by services/mappers. */
public final class BoardUtil {
    public static final String EMPTY_BOARD = "---------";

    private BoardUtil() {
    }

    /** Nine row-major cells for the frontend; empty cells are empty strings. */
    public static List<String> toCells(String board) {
        return board.chars().mapToObj(c -> c == '-' ? "" : String.valueOf((char) c)).toList();
    }
}
