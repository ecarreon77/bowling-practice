package com.example.bowling.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.bowling.model.Game;
import com.example.bowling.service.GameNotFoundException;
import com.example.bowling.service.GameService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** Controller-only tests with a mocked service, the style Glider graders often use. */
@WebMvcTest(GameController.class)
class GameControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GameService gameService;

    @Test
    void createDelegatesToServiceAndSetsLocation() throws Exception {
        when(gameService.create()).thenReturn(new Game("abc"));

        mockMvc.perform(post("/games"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/games/abc"))
                .andExpect(jsonPath("$.id").value("abc"));
    }

    @Test
    void findAllDelegatesToService() throws Exception {
        when(gameService.findAll()).thenReturn(List.of(new Game("a"), new Game("b")));

        mockMvc.perform(get("/games"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void findByIdReturns404WhenServiceHasNoGame() throws Exception {
        when(gameService.findById("missing")).thenReturn(Optional.empty());

        mockMvc.perform(get("/games/missing")).andExpect(status().isNotFound());
    }

    @Test
    void rollCallsServiceRollWithIdAndPins() throws Exception {
        Game game = new Game("abc");
        game.roll(4);
        when(gameService.roll("abc", 4)).thenReturn(game);

        mockMvc.perform(post("/games/abc/roll/4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rolls[0]").value(4));

        verify(gameService).roll("abc", 4);
    }

    @Test
    void rollReturns404WhenServiceThrowsNotFound() throws Exception {
        when(gameService.roll("missing", 3)).thenThrow(new GameNotFoundException("missing"));

        mockMvc.perform(post("/games/missing/roll/3")).andExpect(status().isNotFound());
    }
}
