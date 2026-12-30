package com.svi.training.tictactoe.util;

import com.svi.training.tictactoe.enums.PlayerSymbol;

import java.util.List;

public final class BoardUtil {
    public static final char EMPTY_CELL = ':';
    public static final String EMPTY_BOARD = ":::::::::";

    private static final int[][] WIN_LINES = {
            {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
            {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
            {0, 4, 8}, {2, 4, 6}
    };

    private BoardUtil() {
    }

    public static List<String> toCells(String board) {
        return board.chars().mapToObj(c -> c == EMPTY_CELL ? "" : String.valueOf((char) c)).toList();
    }

    public static String applyMove(String board, int location, PlayerSymbol symbol) {
        char[] cells = board.toCharArray();
        cells[location] = symbol == PlayerSymbol.X ? 'X' : 'O';
        return new String(cells);
    }

    public static PlayerSymbol winnerOf(String board) {
        for (int[] line : WIN_LINES) {
            char first = board.charAt(line[0]);
            if (first != EMPTY_CELL && first == board.charAt(line[1]) && first == board.charAt(line[2])) {
                return first == 'X' ? PlayerSymbol.X : PlayerSymbol.O;
            }
        }
        return null;
    }
}
