package com.example.bowling.controller;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/** End-to-end tests through the real controller and service. */
@SpringBootTest
@AutoConfigureMockMvc
class GameControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private String createGame() throws Exception {
        String body = mockMvc.perform(post("/games"))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    private void roll(String id, int pins) throws Exception {
        mockMvc.perform(post("/games/{id}/roll/{pins}", id, pins)).andExpect(status().isOk());
    }

    @Test
    void createGameReturns201WithLocationHeader() throws Exception {
        String body = mockMvc.perform(post("/games"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.rolls").isEmpty())
                .andExpect(jsonPath("$.score").value(0))
                .andReturn().getResponse().getContentAsString();

        String id = JsonPath.read(body, "$.id");
        mockMvc.perform(get("/games/{id}", id)).andExpect(status().isOk());
        mockMvc.perform(post("/games"))
                .andExpect(header().string("Location", startsWith("/games/")));
    }

    @Test
    void locationHeaderIsExactlyGamesSlashId() throws Exception {
        var response = mockMvc.perform(post("/games")).andReturn().getResponse();
        String id = JsonPath.read(response.getContentAsString(), "$.id");
        assertEquals("/games/" + id, response.getHeader("Location"));
    }

    @Test
    void getAllGamesIncludesCreatedGames() throws Exception {
        String first = createGame();
        String second = createGame();

        mockMvc.perform(get("/games"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem(first)))
                .andExpect(jsonPath("$[*].id", hasItem(second)));
    }

    @Test
    void getGameById() throws Exception {
        String id = createGame();

        mockMvc.perform(get("/games/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));
    }

    @Test
    void getUnknownGameReturns404() throws Exception {
        mockMvc.perform(get("/games/{id}", "does-not-exist"))
                .andExpect(status().isNotFound());
    }

    @Test
    void rollAddsRollAndReturnsUpdatedGame() throws Exception {
        String id = createGame();

        mockMvc.perform(post("/games/{id}/roll/{pins}", id, 7))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.rolls[0]").value(7))
                .andExpect(jsonPath("$.score").value(7));

        mockMvc.perform(get("/games/{id}", id))
                .andExpect(jsonPath("$.rolls.length()").value(1));
    }

    @Test
    void rollOnUnknownGameReturns404() throws Exception {
        mockMvc.perform(post("/games/{id}/roll/{pins}", "does-not-exist", 5))
                .andExpect(status().isNotFound());
    }

    @Test
    void scoreIncludesSpareAndStrikeBonuses() throws Exception {
        String id = createGame();
        roll(id, 10);              // strike: 10 + 3 + 7
        roll(id, 3);
        roll(id, 7);               // spare: 10 + 4
        roll(id, 4);

        mockMvc.perform(get("/games/{id}", id))
                .andExpect(jsonPath("$.score").value(20 + 14 + 4));
    }

    @Test
    void perfectGameScores300AndIsComplete() throws Exception {
        String id = createGame();
        for (int i = 0; i < 12; i++) {
            roll(id, 10);
        }

        mockMvc.perform(get("/games/{id}", id))
                .andExpect(jsonPath("$.score").value(300))
                .andExpect(jsonPath("$.complete").value(true));
    }

    @Test
    @Tag("stretch")
    void pinsOutOfRangeReturns400() throws Exception {
        String id = createGame();

        mockMvc.perform(post("/games/{id}/roll/{pins}", id, 11)).andExpect(status().isBadRequest());
        mockMvc.perform(post("/games/{id}/roll/{pins}", id, -1)).andExpect(status().isBadRequest());
    }

    @Test
    @Tag("stretch")
    void frameTotalOverTenReturns400() throws Exception {
        String id = createGame();
        roll(id, 6);

        mockMvc.perform(post("/games/{id}/roll/{pins}", id, 5)).andExpect(status().isBadRequest());
    }

    @Test
    @Tag("stretch")
    void rollAfterGameCompleteReturns400() throws Exception {
        String id = createGame();
        for (int i = 0; i < 20; i++) {
            roll(id, 1);
        }

        mockMvc.perform(post("/games/{id}/roll/{pins}", id, 1)).andExpect(status().isBadRequest());
    }
}
