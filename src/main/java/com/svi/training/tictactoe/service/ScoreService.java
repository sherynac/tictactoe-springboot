package com.svi.training.tictactoe.service;

import com.svi.training.tictactoe.dto.response.room.GetScoreResponse;
import java.util.UUID;

public interface ScoreService {
    GetScoreResponse getScore(UUID roomId);
    void updateScore(UUID roomId);

}
