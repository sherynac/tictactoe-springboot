package com.svi.training.tictactoe;

import com.svi.training.tictactoe.service.RoomGameCoordinator;
import com.svi.training.tictactoe.service.ScoreService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestExecutionListeners;
import org.springframework.test.context.support.DependencyInjectionTestExecutionListener;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.http.MediaType;
import java.util.UUID;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(properties = {
        "game.history.paths.games=target/test-context-records/games",
        "game.history.paths.players=target/test-context-records/players",
        "game.history.paths.rooms=target/test-context-records/rooms"
})
@TestExecutionListeners(listeners = DependencyInjectionTestExecutionListener.class,
        mergeMode = TestExecutionListeners.MergeMode.REPLACE_DEFAULTS)
class ApplicationContextTests {
    @Autowired RoomGameCoordinator coordinator;
    @Autowired ScoreService scores;
    @Autowired WebApplicationContext context;

    @Test
    void lifecycleServicesAreWired() {
        assertNotNull(coordinator);
        assertNotNull(scores);
    }

    @Test
    void rejectsMissingAndNonIntegralMoveFields() throws Exception {
        var mvc = MockMvcBuilders.webAppContextSetup(context).build();
        String url = "/api/v1/games/" + UUID.randomUUID() + "/moves";
        String player = UUID.randomUUID().toString();
        mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"playerId\":\"" + player + "\",\"symbol\":\"X\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("location"));
        mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"playerId\":\"" + player + "\",\"symbol\":\"X\",\"location\":4.7}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"playerId\":\"" + player + "\",\"symbol\":1,\"location\":4}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"playerId\":\"" + player + "\",\"symbol\":\"X\",\"location\":\"4\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void trimsNamesBeforeValidationAndRejectsNonStrings() throws Exception {
        var mvc = MockMvcBuilders.webAppContextSetup(context).build();
        String name = "P" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        mvc.perform(post("/api/v1/players").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"playerName\":12345}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/v1/players").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"playerName\":\"     " + name + "     \"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.playerName").value(name));
        mvc.perform(post("/api/v1/players").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"playerName\":\"  " + name + "  \"}"))
                .andExpect(status().isConflict());
    }
}
