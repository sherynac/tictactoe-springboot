package com.svi.training.tictactoe.realtime;

import com.svi.training.tictactoe.event.RoomGameStartedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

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
}
