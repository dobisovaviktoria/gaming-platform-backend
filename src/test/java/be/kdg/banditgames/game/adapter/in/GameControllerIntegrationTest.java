package be.kdg.banditgames.game.adapter.in;

import be.kdg.banditgames.TestContainersConfig;
import be.kdg.banditgames.game.adapter.out.game.GameJpaEntity;
import be.kdg.banditgames.game.adapter.out.game.GameJpaRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestContainersConfig.class)
class GameControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GameJpaRepository gameRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        GameJpaEntity game = new GameJpaEntity(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Chess",
                "https://example.com/chess",
                "https://example.com/chess.png",
                "Classic chess game",
                "Standard rules",
                2,
                true
        );
        gameRepository.save(game);
    }

    @AfterEach
    void tearDown() {
        gameRepository.deleteAll();
    }

    @Test
    @WithMockUser(roles = {"player"})
    void shouldGetAllGames() throws Exception {
        //Arrange
        final var request = get("/api/games");

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Chess"))
                .andExpect(jsonPath("$[0].maxPlayers").value(2));
    }

    @Test
    void shouldNotGetGamesWhenNotAuthenticated() throws Exception {
        //Arrange
        final var request = get("/api/games");

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = {"player"})
    void shouldGetGameById() throws Exception {
        //Arrange
        GameJpaEntity game = gameRepository.findAll().getFirst();
        final var request = get("/api/games/" + game.getId());

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.name").value("Chess"))
                .andExpect(jsonPath("$.maxPlayers").value(2));
    }

    @Test
    @WithMockUser(roles = {"player"})
    void shouldReturnNotFoundForNonExistentGame() throws Exception {
        //Arrange
        UUID nonExistentId = UUID.randomUUID();
        final var request = get("/api/games/" + nonExistentId);

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldAddGame() throws Exception {
        //Arrange
        UUID ownerId = UUID.randomUUID();

        String gameJson = """
                {
                    "name": "Poker",
                    "url": "https://example.com/poker",
                    "pictureUrl": "https://example.com/poker.png",
                    "description": "Card game",
                    "rules": "Texas Hold'em",
                    "maxPlayers": 8
                }
                """;

        //Act & Assert
        mockMvc.perform(
                        post("/api/games")
                                .with(jwt().jwt(jwt -> {
                                    jwt.claim("sub", ownerId.toString());
                                    jwt.claim("email", "dev@example.com");
                                }).authorities(() -> "ROLE_developer"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(gameJson)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Poker"))
                .andExpect(jsonPath("$.maxPlayers").value(8));
    }

    @Test
    void shouldNotAddGameWhenNotAuthenticated() throws Exception {
        //Arrange
        String gameJson = """
                {
                    "name": "Poker",
                    "url": "https://example.com/poker",
                    "pictureUrl": "https://example.com/poker.png",
                    "description": "Card game",
                    "rules": "Texas Hold'em",
                    "maxPlayers": 8
                }
                """;

        final var request = post("/api/games")
                .contentType(MediaType.APPLICATION_JSON)
                .content(gameJson);

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isUnauthorized());
    }
}