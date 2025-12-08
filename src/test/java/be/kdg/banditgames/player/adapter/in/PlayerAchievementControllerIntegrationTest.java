package be.kdg.banditgames.player.adapter.in;

import be.kdg.banditgames.TestContainersConfig;
import be.kdg.banditgames.player.adapter.out.playerAchievement.PlayerAchievementEntity;
import be.kdg.banditgames.player.adapter.out.playerAchievement.PlayerAchievementRepository;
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

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestContainersConfig.class)
class PlayerAchievementControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PlayerAchievementRepository achievementRepository;

    private UUID testPlayerId;
    private UUID testGameId;
    private UUID testAchievementId;

    @BeforeEach
    void setUp() {
        testPlayerId = UUID.randomUUID();
        testGameId = UUID.randomUUID();
        testAchievementId = UUID.randomUUID();

        PlayerAchievementEntity progress = new PlayerAchievementEntity();
        progress.setId(UUID.randomUUID());
        progress.setPlayerId(testPlayerId);
        progress.setAchievementId(testAchievementId.toString());
        progress.setUnlocked(true);
        progress.setUnlockedAt(LocalDateTime.now());
        achievementRepository.save(progress);
    }

    @AfterEach
    void tearDown() {
        achievementRepository.deleteAll();
    }

    @Test
    void shouldGetPlayerAchievementsForGame() throws Exception {
        //Arrange
        final var request = get("/api/players/" + testPlayerId + "/games/" + testGameId + "/achievements")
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
                .andExpect(jsonPath("$.gameId").value(testGameId.toString()))
                .andExpect(jsonPath("$.achievements").isArray());
    }

    @Test
    void shouldNotGetAchievementsWhenNotAuthenticated() throws Exception {
        //Arrange
        final var request = get("/api/players/" + testPlayerId + "/games/" + testGameId + "/achievements");

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldGetAllPlayerAchievements() throws Exception {
        //Arrange
        final var request = get("/api/players/" + testPlayerId + "/achievements")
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
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    void shouldGetEmptyAchievementsForNonExistentPlayer() throws Exception {
        //Arrange
        UUID nonExistentPlayerId = UUID.randomUUID();

        final var request = get("/api/players/" + nonExistentPlayerId + "/achievements")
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
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void shouldGetAchievementsAsDeveloper() throws Exception {
        //Arrange
        final var request = get("/api/players/" + testPlayerId + "/games/" + testGameId + "/achievements")
                .with(jwt().jwt(jwt -> {
                    jwt.claim("sub", testPlayerId.toString());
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
    void shouldReturnCorrectAchievementCounts() throws Exception {
        //Arrange
        final var request = get("/api/players/" + testPlayerId + "/games/" + testGameId + "/achievements")
                .with(jwt().jwt(jwt -> {
                    jwt.claim("sub", testPlayerId.toString());
                    jwt.claim("email", "player@example.com");
                }).authorities(() -> "ROLE_player"));

        //Act
        final var response = mockMvc.perform(request);

        //Assert
        response.andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unlockedCount").isNumber())
                .andExpect(jsonPath("$.totalCount").isNumber());
    }
}