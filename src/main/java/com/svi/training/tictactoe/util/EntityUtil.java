package com.svi.training.tictactoe.util;

import com.svi.training.tictactoe.exception.ResourceNotFoundException;

import java.util.Optional;

public final class EntityUtil {
    private EntityUtil() {
    }

    public static <T> T getOrThrow(Optional<T> optional, String notFoundMessage) {
        return optional.orElseThrow(() -> new ResourceNotFoundException(notFoundMessage));
    }
}
