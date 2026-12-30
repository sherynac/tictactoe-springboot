package com.svi.training.tictactoe.realtime;

import com.svi.training.tictactoe.event.GameChangedEvent;
import com.svi.training.tictactoe.event.GameMoveRejectedEvent;
import com.svi.training.tictactoe.event.RoomGameStartedEvent;
import com.svi.training.tictactoe.event.RematchRequestedEvent;
import com.svi.training.tictactoe.event.RoomLobbyChangedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class RoomGameEventListener {
    private final SimpMessagingTemplate messagingTemplate;

    public RoomGameEventListener(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @EventListener
    public void onLobbyChanged(RoomLobbyChangedEvent event) {
        messagingTemplate.convertAndSend("/topic/lobby", event.lobby());
    }

    @EventListener
    public void onGameStarted(RoomGameStartedEvent event) {
        messagingTemplate.convertAndSend("/topic/rooms/" + event.roomId(), event.game());
    }

    @EventListener
    public void onGameChanged(GameChangedEvent event) {
        messagingTemplate.convertAndSend("/topic/rooms/" + event.roomId(), event.game());
    }

    @EventListener
    public void onRematchRequested(RematchRequestedEvent event) {
        messagingTemplate.convertAndSend("/topic/rooms/" + event.roomId() + "/rematch", event.notification());
    }

    @EventListener
    public void onGameMoveRejected(GameMoveRejectedEvent event) {
        messagingTemplate.convertAndSend("/topic/rooms/" + event.roomId() + "/errors",
                (Object) Map.of("playerId", String.valueOf(event.playerId()), "message", event.message()));
    }
}
