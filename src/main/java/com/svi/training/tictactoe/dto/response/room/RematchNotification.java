package com.svi.training.tictactoe.dto.response.room;

import java.util.UUID;

public record RematchNotification(UUID gameId, UUID requestedBy) {
}
