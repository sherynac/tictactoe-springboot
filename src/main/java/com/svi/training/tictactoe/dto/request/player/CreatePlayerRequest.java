package com.svi.training.tictactoe.dto.request.player;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreatePlayerRequest(
        @NotBlank(message = "Player name is required")
        @Size(max = 15, message = "Player name must not exceed 15 characters")
        @Pattern(regexp = "^[A-Za-z0-9 ]+$", message = "Player name must contain only letters, numbers and spaces")
        @tools.jackson.databind.annotation.JsonDeserialize(using = StrictStringDeserializer.class)
        String playerName
) {
    public CreatePlayerRequest {
        playerName = playerName == null ? null : playerName.trim();
    }
}
