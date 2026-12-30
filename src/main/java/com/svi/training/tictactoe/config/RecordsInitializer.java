package com.svi.training.tictactoe.config;

import com.svi.training.tictactoe.util.FileUtil;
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
        FileUtil.createDirectories(config.getGamesPath());
        FileUtil.createDirectories(config.getPlayersPath());
        FileUtil.createDirectories(config.getRoomsPath());
        FileUtil.createDirectories(config.getPlayerGamesPath());
    }
}
