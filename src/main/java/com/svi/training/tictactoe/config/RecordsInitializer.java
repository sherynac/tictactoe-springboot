package com.svi.training.tictactoe.config;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;

@Component
public class RecordsInitializer {

    private final RecordsConfig config;

    public RecordsInitializer(RecordsConfig config) {
        this.config = config;
    }

    @PostConstruct
    public void initialize() throws IOException {
        Files.createDirectories(config.getGamesPath());
        Files.createDirectories(config.getPlayersPath());
        Files.createDirectories(config.getRoomsPath());
        Files.createDirectories(config.getMovesPath());
        Files.createDirectories(config.getScoresPath());
    }
}