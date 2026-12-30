package com.svi.training.tictactoe.event;

import com.svi.training.tictactoe.dto.response.room.RematchNotification;
import java.util.UUID;

public record RematchRequestedEvent(UUID roomId, RematchNotification notification) {
}
