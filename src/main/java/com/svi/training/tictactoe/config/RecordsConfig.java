package com.svi.training.tictactoe.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

import java.nio.file.Path;

@Configuration
@ConfigurationProperties(prefix = "game.history.paths")
@Validated
public class RecordsConfig {

    @NotBlank
    private String games;

    @NotBlank
    private String players;

    @NotBlank
    private String rooms;

    @NotBlank
    private String playerGames;

    public Path getGamesPath() {
        return Path.of(games);
    }

    public Path getPlayersPath() {
        return Path.of(players);
    }

    public Path getRoomsPath() {
        return Path.of(rooms);
    }

    public Path getPlayerGamesPath() {
        return Path.of(playerGames);
    }

    public String getGames() {
        return games;
    }

    public void setGames(String games) {
        this.games = games;
    }

    public String getPlayers() {
        return players;
    }

    public void setPlayers(String players) {
        this.players = players;
    }

    public String getRooms() {
        return rooms;
    }

    public void setRooms(String rooms) {
        this.rooms = rooms;
    }

    public String getPlayerGames() {
        return playerGames;
    }

    public void setPlayerGames(String playerGames) {
        this.playerGames = playerGames;
    }
}