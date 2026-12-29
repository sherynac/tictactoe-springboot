package com.svi.training.tictactoe.entity;

import com.svi.training.tictactoe.enums.GameStatus;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Getter
@Setter
public class Game {
    private UUID gameId;
    private UUID roomId;
    private UUID hostPlayerId;
    private UUID guestPlayerId;
    private GameStatus gameStatus;

}
