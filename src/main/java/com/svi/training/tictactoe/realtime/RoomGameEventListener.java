package com.svi.training.tictactoe.realtime;

import com.svi.training.tictactoe.event.*;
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

    @EventListener
    public void onRoomPlayerLeft(RoomPlayerLeftEvent event) {
        messagingTemplate.convertAndSend("/topic/rooms/" + event.roomId() + "/presence",
                (Object) Map.of("type", "PLAYER_LEFT", "playerId", event.playerId().toString()));
    }
}
