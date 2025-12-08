package be.kdg.banditgames.gamesession.adapter.in;

import be.kdg.banditgames.TestContainersConfig;
import be.kdg.banditgames.gamesession.adapter.out.SessionPlayerStats.SessionPlayerStatsJpaRepository;
import be.kdg.banditgames.gamesession.adapter.out.gameSession.GameSessionEntity;
import be.kdg.banditgames.gamesession.adapter.out.gameSession.GameSessionJpaRepository;
import be.kdg.banditgames.gamesession.domain.valueobject.GameSessionStatus;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestContainersConfig.class)
class GameSessionControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GameSessionJpaRepository sessionRepository;

    @Autowired
    private SessionPlayerStatsJpaRepository statsRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private UUID testSessionId;
    private UUID player1Id;
    private UUID player2Id;

    @BeforeEach
    void setUp() {
        player1Id = UUID.randomUUID();
        player2Id = UUID.randomUUID();
        testSessionId = UUID.randomUUID();

        GameSessionEntity session = new GameSessionEntity();
        session.setId(testSessionId);
        session.setGameId(UUID.randomUUID().toString());
        session.setPlayerIds(List.of(player1Id, player2Id));
        session.setStartedAt(LocalDateTime.now());
        session.setStatus(GameSessionStatus.IN_PROGRESS);
        sessionRepository.save(session);
    }

    @AfterEach
    void tearDown() {
        statsRepository.deleteAll();
        sessionRepository.deleteAll();
    }

    @Test
    @WithMockUser(roles = {"player"})
    void shouldCreateGameSession() throws Exception {
        //Arrange
        String gameId = UUID.randomUUID().toString();
        List<UUID> playerIds = List.of(UUID.randomUUID(), UUID.randomUUID());
        String requestJson = String.format("""
                {
                    "gameId": "%s",
                    "playerIds": ["%s", "%s"]
                }
                """, gameId, playerIds.get(0), playerIds.get(1));

        final var request = post("/api/sessions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson);

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.sessionId").exists())
                .andExpect(jsonPath("$.gameId").value(gameId))
                .andExpect(jsonPath("$.playerIds", hasSize(2)));
    }

    @Test
    void shouldNotCreateSessionWhenNotAuthenticated() throws Exception {
        //Arrange
        String requestJson = """
                {
                    "gameId": "test-game",
                    "playerIds": ["player1", "player2"]
                }
                """;

        final var request = post("/api/sessions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson);

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = {"developer"})
    void shouldCompleteSession() throws Exception {
        //Arrange
        String requestJson = String.format("""
                {
                    "winnerId": "%s"
                }
                """, player1Id);

        final var request = post("/api/sessions/" + testSessionId + "/complete")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson);

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isOk());
    }

    @Test
    void shouldNotCompleteSessionWhenNotAuthenticated() throws Exception {
        //Arrange
        String requestJson = String.format("""
                {
                    "winnerId": "%s"
                }
                """, player1Id);

        final var request = post("/api/sessions/" + testSessionId + "/complete")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson);

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = {"player"})
    void shouldCreateSessionWithMultiplePlayers() throws Exception {
        //Arrange
        String gameId = UUID.randomUUID().toString();
        List<UUID> playerIds = List.of(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID()
        );
        String requestJson = String.format("""
                {
                    "gameId": "%s",
                    "playerIds": ["%s", "%s", "%s", "%s"]
                }
                """, gameId, playerIds.get(0), playerIds.get(1), playerIds.get(2), playerIds.get(3));

        final var request = post("/api/sessions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson);

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.playerIds", hasSize(4)));
    }
}