package be.kdg.banditgames.player.adapter.in;

import be.kdg.banditgames.TestContainersConfig;
import be.kdg.banditgames.player.adapter.out.playerStats.PlayerStatsEntity;
import be.kdg.banditgames.player.adapter.out.playerStats.PlayerStatsRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestContainersConfig.class)
class PlayerStatsControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PlayerStatsRepository statsRepository;

    private UUID testPlayerId;
    private String testGameId;

    @BeforeEach
    void setUp() {
        testPlayerId = UUID.randomUUID();
        testGameId = UUID.randomUUID().toString();

        PlayerStatsEntity stats = new PlayerStatsEntity();
        stats.setId(UUID.randomUUID());
        stats.setPlayerId(testPlayerId);
        stats.setGameId(testGameId);
        stats.setGamesPlayed(10);
        stats.setWins(6);
        stats.setLosses(4);
        stats.setTotalScore(1500);
        stats.setTotalKills(50);
        stats.setCurrentWinStreak(3);
        stats.setPerfectGames(1);
        statsRepository.save(stats);
    }

    @AfterEach
    void tearDown() {
        statsRepository.deleteAll();
    }

    @Test
    void shouldGetPlayerStats() throws Exception {
        //Arrange
        final var request = get("/api/players/" + testPlayerId + "/games/" + testGameId + "/stats")
                .with(jwt().jwt(jwt -> {
                    jwt.claim("sub", testPlayerId.toString());
                    jwt.claim("email", "player@example.com");
                }).authorities(() -> "ROLE_player"));

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.playerId").value(testPlayerId.toString()))
                .andExpect(jsonPath("$.gameId").value(testGameId))
                .andExpect(jsonPath("$.gamesPlayed").value(10))
                .andExpect(jsonPath("$.wins").value(6))
                .andExpect(jsonPath("$.losses").value(4))
                .andExpect(jsonPath("$.totalScore").value(1500))
                .andExpect(jsonPath("$.totalKills").value(50))
                .andExpect(jsonPath("$.currentWinStreak").value(3))
                .andExpect(jsonPath("$.perfectGames").value(1));
    }

    @Test
    void shouldNotGetStatsWhenNotAuthenticated() throws Exception {
        //Arrange
        final var request = get("/api/players/" + testPlayerId + "/games/" + testGameId + "/stats");

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldGetStatsAsDeveloper() throws Exception {
        //Arrange
        final var request = get("/api/players/" + testPlayerId + "/games/" + testGameId + "/stats")
                .with(jwt().jwt(jwt -> {
                    jwt.claim("sub", UUID.randomUUID().toString());
                    jwt.claim("email", "dev@example.com");
                }).authorities(() -> "ROLE_developer"));

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.playerId").value(testPlayerId.toString()));
    }

    @Test
    void shouldGetStatsForDifferentGame() throws Exception {
        //Arrange
        String anotherGameId = UUID.randomUUID().toString();

        PlayerStatsEntity stats = new PlayerStatsEntity();
        stats.setId(UUID.randomUUID());
        stats.setPlayerId(testPlayerId);
        stats.setGameId(anotherGameId);
        stats.setGamesPlayed(5);
        stats.setWins(3);
        stats.setLosses(2);
        stats.setTotalScore(750);
        stats.setTotalKills(25);
        stats.setCurrentWinStreak(2);
        stats.setPerfectGames(0);
        statsRepository.save(stats);

        final var request = get("/api/players/" + testPlayerId + "/games/" + anotherGameId + "/stats")
                .with(jwt().jwt(jwt -> {
                    jwt.claim("sub", testPlayerId.toString());
                    jwt.claim("email", "player@example.com");
                }).authorities(() -> "ROLE_player"));

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gameId").value(anotherGameId))
                .andExpect(jsonPath("$.gamesPlayed").value(5))
                .andExpect(jsonPath("$.wins").value(3));
    }

    @Test
    void shouldReturnDefaultStatsForNonExistentPlayerGame() throws Exception {
        //Arrange
        UUID nonExistentPlayerId = UUID.randomUUID();
        String nonExistentGameId = UUID.randomUUID().toString();

        final var request = get("/api/players/" + nonExistentPlayerId + "/games/" + nonExistentGameId + "/stats")
                .with(jwt().jwt(jwt -> {
                    jwt.claim("sub", testPlayerId.toString());
                    jwt.claim("email", "player@example.com");
                }).authorities(() -> "ROLE_player"));

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gamesPlayed").value(0))
                .andExpect(jsonPath("$.wins").value(0))
                .andExpect(jsonPath("$.losses").value(0));
    }

    @Test
    void shouldGetStatsWithZeroWinStreak() throws Exception {
        //Arrange
        String gameId = UUID.randomUUID().toString();

        PlayerStatsEntity stats = new PlayerStatsEntity();
        stats.setId(UUID.randomUUID());
        stats.setPlayerId(testPlayerId);
        stats.setGameId(gameId);
        stats.setGamesPlayed(8);
        stats.setWins(4);
        stats.setLosses(4);
        stats.setTotalScore(800);
        stats.setTotalKills(30);
        stats.setCurrentWinStreak(0);
        stats.setPerfectGames(0);
        statsRepository.save(stats);

        final var request = get("/api/players/" + testPlayerId + "/games/" + gameId + "/stats")
                .with(jwt().jwt(jwt -> {
                    jwt.claim("sub", testPlayerId.toString());
                    jwt.claim("email", "player@example.com");
                }).authorities(() -> "ROLE_player"));

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentWinStreak").value(0));
    }

    @Test
    void shouldGetStatsForPlayerWithHighScore() throws Exception {
        //Arrange
        String gameId = UUID.randomUUID().toString();

        PlayerStatsEntity stats = new PlayerStatsEntity();
        stats.setId(UUID.randomUUID());
        stats.setPlayerId(testPlayerId);
        stats.setGameId(gameId);
        stats.setGamesPlayed(100);
        stats.setWins(75);
        stats.setLosses(25);
        stats.setTotalScore(10000);
        stats.setTotalKills(500);
        stats.setCurrentWinStreak(15);
        stats.setPerfectGames(10);
        statsRepository.save(stats);

        final var request = get("/api/players/" + testPlayerId + "/games/" + gameId + "/stats")
                .with(jwt().jwt(jwt -> {
                    jwt.claim("sub", testPlayerId.toString());
                    jwt.claim("email", "player@example.com");
                }).authorities(() -> "ROLE_player"));

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalScore").value(10000))
                .andExpect(jsonPath("$.totalKills").value(500))
                .andExpect(jsonPath("$.currentWinStreak").value(15))
                .andExpect(jsonPath("$.perfectGames").value(10));
    }
}