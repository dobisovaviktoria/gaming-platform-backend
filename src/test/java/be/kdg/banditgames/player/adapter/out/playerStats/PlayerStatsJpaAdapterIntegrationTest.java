package be.kdg.banditgames.player.adapter.out.playerStats;

import be.kdg.banditgames.TestContainersConfig;
import be.kdg.banditgames.game.domain.valueobject.GameId;
import be.kdg.banditgames.player.domain.PlayerGameStats;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@Import(TestContainersConfig.class)
class PlayerStatsJpaAdapterIntegrationTest {
    @Autowired
    private PlayerStatsJpaAdapter sut;
    @Autowired
    private PlayerStatsRepository playerStatsRepository;

    private UUID testPlayerId;
    private String testGameId;

    @BeforeEach
    void setUp() {
        testPlayerId = UUID.randomUUID();
        testGameId = UUID.randomUUID().toString();
    }

    @AfterEach
    void tearDown() {
        playerStatsRepository.deleteAll();
    }

    @Test
    void shouldFindOrCreateEmptyStats() {
        //Arrange & Act
        PlayerGameStats result = sut.findStats(testPlayerId, testGameId);

        //Assert
        assertNotNull(result);
        assertEquals(0, result.wins());
        assertEquals(0, result.losses());
    }

    @Test
    void shouldSaveStats() {
        //Arrange
        PlayerId playerId = PlayerId.fromString(testPlayerId.toString());
        GameId gameId = new GameId(UUID.fromString(testGameId));
        PlayerGameStats stats = PlayerGameStats.empty(playerId, gameId);

        //Act
        PlayerGameStats saved = sut.save(stats);

        //Assert
        assertNotNull(saved.id());
        PlayerGameStats found = sut.findStats(testPlayerId, testGameId);
        assertEquals(0, found.wins());
    }

    @Test
    void shouldUpdateExistingStats() {
        //Arrange
        PlayerId playerId = PlayerId.fromString(testPlayerId.toString());
        GameId gameId = new GameId(UUID.fromString(testGameId));
        PlayerGameStats stats = PlayerGameStats.empty(playerId, gameId);
        sut.save(stats);

        //Act
        PlayerGameStats updated = stats.withWin(playerId, gameId, 100, 5, false);
        PlayerGameStats saved = sut.save(updated);

        //Assert
        assertEquals(1, saved.wins());
        assertEquals(100, saved.totalScore());
    }

    @Test
    void shouldReturnEmptyStatsForUnknownPlayer() {
        // Arrange
        UUID unknownPlayer = UUID.randomUUID();

        // Act
        PlayerGameStats result = sut.findStats(unknownPlayer, testGameId);

        // Assert
        assertEquals(0, result.wins());
        assertEquals(0, result.losses());
    }

    @Test
    void shouldReturnEmptyStatsForUnknownGame() {
        // Arrange
        String unknownGame = UUID.randomUUID().toString();

        // Act
        PlayerGameStats result = sut.findStats(testPlayerId, unknownGame);

        // Assert
        assertEquals(0, result.wins());
        assertEquals(0, result.losses());
    }

    @Test
    void shouldCreateNewStatsWhenSavingForFirstTime() {
        // Arrange
        PlayerId playerId = PlayerId.fromString(testPlayerId.toString());
        GameId gameId = new GameId(UUID.fromString(testGameId));

        PlayerGameStats stats = PlayerGameStats.empty(playerId, gameId);

        // Act
        PlayerGameStats saved = sut.save(stats);

        // Assert
        assertNotNull(saved.id());
        assertEquals(playerId, saved.playerId());
        assertEquals(gameId, saved.gameId());
    }

    @Test
    void shouldOverwriteExistingStatsOnSecondSave() {
        // Arrange
        PlayerId playerId = PlayerId.fromString(testPlayerId.toString());
        GameId gameId = new GameId(UUID.fromString(testGameId));

        PlayerGameStats stats = PlayerGameStats.empty(playerId, gameId);
        sut.save(stats);

        // Act
        PlayerGameStats updated = stats.withWin(playerId, gameId, 50, 3, false);
        sut.save(updated);

        PlayerGameStats found = sut.findStats(testPlayerId, testGameId);

        // Assert
        assertEquals(1, found.wins());
        assertEquals(50, found.totalScore());
    }

    @Test
    void shouldKeepStatsIndependentBetweenGames() {
        // Arrange
        PlayerId playerId = PlayerId.fromString(testPlayerId.toString());
        String secondGameId = UUID.randomUUID().toString();

        GameId game1 = new GameId(UUID.fromString(testGameId));
        GameId game2 = new GameId(UUID.fromString(secondGameId));

        PlayerGameStats stats1 = PlayerGameStats.empty(playerId, game1);
        PlayerGameStats stats2 = PlayerGameStats.empty(playerId, game2);

        sut.save(stats1.withWin(playerId, game1, 10, 1, false));
        sut.save(stats2.withLoss(playerId, game2));

        // Act
        PlayerGameStats result1 = sut.findStats(testPlayerId, testGameId);
        PlayerGameStats result2 = sut.findStats(testPlayerId, secondGameId);

        // Assert
        assertEquals(1, result1.wins());
        assertEquals(1, result2.losses());
    }

    @Test
    void shouldKeepStatsIndependentBetweenPlayers() {
        // Arrange
        UUID otherPlayer = UUID.randomUUID();

        PlayerId p1 = PlayerId.fromString(testPlayerId.toString());
        PlayerId p2 = PlayerId.fromString(otherPlayer.toString());

        GameId gameId = new GameId(UUID.fromString(testGameId));

        sut.save(PlayerGameStats.empty(p1, gameId).withWin(p1, gameId, 20, 1, false));
        sut.save(PlayerGameStats.empty(p2, gameId).withLoss(p2, gameId));

        // Act
        PlayerGameStats stats1 = sut.findStats(testPlayerId, testGameId);
        PlayerGameStats stats2 = sut.findStats(otherPlayer, testGameId);

        // Assert
        assertEquals(1, stats1.wins());
        assertEquals(1, stats2.losses());
    }

    @Test
    void shouldHandleVeryLargeScoreValues() {
        // Arrange
        PlayerId playerId = PlayerId.fromString(testPlayerId.toString());
        GameId game = new GameId(UUID.fromString(testGameId));

        PlayerGameStats stats = PlayerGameStats.empty(playerId, game);

        // Act
        PlayerGameStats updated = stats.withWin(playerId, game, Integer.MAX_VALUE, 10, false);
        sut.save(updated);

        PlayerGameStats found = sut.findStats(testPlayerId, testGameId);

        // Assert
        assertEquals(Integer.MAX_VALUE, found.totalScore());
    }

    @Test
    void shouldNotResetStatsWhenCallingFindWithoutSaving() {
        // Arrange
        PlayerId playerId = PlayerId.fromString(testPlayerId.toString());
        GameId game = new GameId(UUID.fromString(testGameId));

        PlayerGameStats stats = PlayerGameStats.empty(playerId, game)
                .withWin(playerId, game, 50, 1, false);

        sut.save(stats);

        // Act
        PlayerGameStats found = sut.findStats(testPlayerId, testGameId);

        // Assert
        assertEquals(1, found.wins());
        assertEquals(50, found.totalScore());
    }

    @Test
    void shouldReturnNewStatsIfExistingWasDeleted() {
        // Arrange
        PlayerId playerId = PlayerId.fromString(testPlayerId.toString());
        GameId game = new GameId(UUID.fromString(testGameId));

        PlayerGameStats stats = PlayerGameStats.empty(playerId, game)
                .withWin(playerId, game, 20, 1, false);
        sut.save(stats);

        playerStatsRepository.deleteAll();

        // Act
        PlayerGameStats result = sut.findStats(testPlayerId, testGameId);

        // Assert
        assertEquals(0, result.wins());
        assertEquals(0, result.losses());
    }
}