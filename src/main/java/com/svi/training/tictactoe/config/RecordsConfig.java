package com.svi.training.tictactoe.config;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

import java.nio.file.Path;

@Getter
@Setter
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
    private String moves;

    @NotBlank
    private String scores;

    public Path getMovesPath() {
        return Path.of(moves);
    }

    public Path getScoresPath() {
        return Path.of(scores);
    }

    public Path getGamesPath() {
        return Path.of(games);
    }

    public Path getPlayersPath() {
        return Path.of(players);
    }

    public Path getRoomsPath() {
        return Path.of(rooms);
    }

}
