package com.svi.training.tictactoe.entity;

import lombok.Getter;
import lombok.Setter;
import java.util.UUID;

@Getter
@Setter
public class RoomScore {
    private UUID roomId;
    private int hostWins;
    private int guestWins;
    private int draws;
}
