package com.svi.training.tictactoe.config;

import com.svi.training.tictactoe.util.FileUtils;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

@Component
public class RecordsInitializer {

    private final RecordsConfig config;

    public RecordsInitializer(RecordsConfig config) {
        this.config = config;
    }

    @PostConstruct
    public void initialize() {
        FileUtils.createDirectories(config.getGamesPath());
        FileUtils.createDirectories(config.getPlayersPath());
        FileUtils.createDirectories(config.getRoomsPath());
        FileUtils.createDirectories(config.getPlayerGamesPath());
    }
}
