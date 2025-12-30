package be.kdg.banditgames.gamesession.adapter.in;

import be.kdg.banditgames.TestContainersConfig;
import be.kdg.banditgames.gamesession.adapter.out.gameRules.GameRulesEntity;
import be.kdg.banditgames.gamesession.adapter.out.gameRules.GameRulesJpaRepository;
import be.kdg.banditgames.gamesession.adapter.out.gameSession.GameSessionJpaRepository;
import be.kdg.banditgames.gamesession.adapter.out.lobby.LobbyTicketEntity;
import be.kdg.banditgames.gamesession.adapter.out.lobby.LobbyTicketJpaRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestContainersConfig.class)
class LobbyControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LobbyTicketJpaRepository lobbyRepository;

    @Autowired
    private GameRulesJpaRepository gameRulesRepository;

    @Autowired
    private GameSessionJpaRepository sessionRepository;

    private UUID testGameId;
    private String testPlayerId;

    @BeforeEach
    void setUp() {
        testGameId = UUID.randomUUID();
        testPlayerId = UUID.randomUUID().toString();

        GameRulesEntity rules = new GameRulesEntity();
        rules.setGameId(testGameId);
        rules.setMaxPlayers(2);
        gameRulesRepository.save(rules);
    }

    @AfterEach
    void tearDown() {
        sessionRepository.deleteAll();
        lobbyRepository.deleteAll();
        gameRulesRepository.deleteAll();
    }

    @Test
    void shouldJoinLobbyWhenNoOpponents() throws Exception {
        //Arrange
        String requestJson = String.format("""
                {
                    "gameId": "%s"
                }
                """, testGameId);

        final var request = post("/api/lobbies/join")
                .with(jwt().jwt(jwt -> {
                    jwt.claim("sub", testPlayerId);
                    jwt.claim("email", "dev@example.com");
                    jwt.claim("preferred_username", "testuser");
                }).authorities(() -> "ROLE_developer"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson);

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value("WAITING"))
                .andExpect(jsonPath("$.sessionId").doesNotExist());
    }

    @Test
    void shouldNotJoinLobbyWhenNotAuthenticated() throws Exception {
        //Arrange
        String requestJson = String.format("""
                {
                    "gameId": "%s"
                }
                """, testGameId);

        final var request = post("/api/lobbies/join")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson);

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldCheckLobbyStatus() throws Exception {
        //Arrange
        UUID playerId = UUID.fromString(testPlayerId);
        LobbyTicketEntity ticket = new LobbyTicketEntity(
                UUID.randomUUID(),
                testGameId,
                playerId,
                LocalDateTime.now()
        );
        lobbyRepository.save(ticket);

        final var request = get("/api/lobbies/status/" + testGameId)
                .with(jwt().jwt(jwt -> {
                    jwt.claim("sub", playerId.toString());
                    jwt.claim("email", "dev@example.com");
                    jwt.claim("preferred_username", "testuser");
                }).authorities(() -> "ROLE_developer"));

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").exists());
    }

    @Test
    void shouldNotCheckLobbyStatusWhenNotAuthenticated() throws Exception {
        //Arrange
        final var request = get("/api/lobbies/status/" + testGameId);

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnWaitingStatusWhenPlayerInLobby() throws Exception {
        //Arrange
        UUID playerId = UUID.fromString(testPlayerId);

        String requestJson = String.format("""
                {
                    "gameId": "%s"
                }
                """, testGameId);

        final var firstRequest = post("/api/lobbies/join")
                .with(jwt().jwt(jwt -> {
                    jwt.claim("sub", playerId.toString());
                    jwt.claim("email", "dev@example.com");
                    jwt.claim("preferred_username", "testuser");
                }).authorities(() -> "ROLE_developer"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson);

        mockMvc.perform(firstRequest)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("WAITING"));

        // Act
        final var secondRequest = post("/api/lobbies/join")
                .with(jwt().jwt(jwt -> {
                    jwt.claim("sub", playerId.toString());
                    jwt.claim("email", "dev@example.com");
                    jwt.claim("preferred_username", "testuser");
                }).authorities(() -> "ROLE_developer"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson);

        final var response = mockMvc.perform(secondRequest);

        //Assert
        response.andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("WAITING"));
    }
}