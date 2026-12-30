package com.svi.training.tictactoe.dto.response.room;

public record GetScoreResponse(int hostWins, int guestWins, int draws) {
}