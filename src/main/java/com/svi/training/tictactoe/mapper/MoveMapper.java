package com.svi.training.tictactoe.mapper;

import com.svi.training.tictactoe.dto.request.game.SaveMoveRequest;
import com.svi.training.tictactoe.entity.Move;
import com.svi.training.tictactoe.enums.PlayerSymbol;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class MoveMapper {

    public Move toEntity(UUID gameId, SaveMoveRequest request, PlayerSymbol symbol, Instant dateSave) {
        Move move = new Move();
        move.setGameId(gameId);
        move.setPlayerId(request.playerId());
        move.setSymbol(symbol);
        move.setLocation(request.location());
        move.setDateSave(dateSave);
        return move;
    }
}
