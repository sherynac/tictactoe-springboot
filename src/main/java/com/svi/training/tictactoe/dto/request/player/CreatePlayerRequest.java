package com.svi.training.tictactoe.dto.request.player;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreatePlayerRequest(
        @NotBlank(message = "Player name is required")
        @Size(max = 100, message = "Player name must not exceed 100 characters")
        String playerName
) {
}
