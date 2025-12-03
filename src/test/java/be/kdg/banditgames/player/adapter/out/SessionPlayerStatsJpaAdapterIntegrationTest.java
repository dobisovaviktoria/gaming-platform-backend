package be.kdg.banditgames.player.adapter.out;

import be.kdg.banditgames.player.domain.PlayerGameStats;
import be.kdg.banditgames.player.adapter.out.playerStats.PlayerStatsJpaAdapter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class SessionPlayerStatsJpaAdapterIntegrationTest {

    @Autowired
    private PlayerStatsJpaAdapter playerStatsJpaAdapter;

    private UUID playerId;
    private String gameId;

    @BeforeEach
    void setUp() {
        playerId = UUID.randomUUID();
        gameId = "game-123";
    }

    @Test
    void testSaveAndRetrieveStats() {
        // Arrange
        PlayerGameStats stats = new PlayerGameStats(
                5, 2, 1, 8, 1500, 20, 3, 1
        );

        // Act
        playerStatsJpaAdapter.save(playerId, gameId, stats);
        PlayerGameStats retrieved = playerStatsJpaAdapter.getStats(playerId, gameId);

        // Assert
        assertThat(retrieved.wins()).isEqualTo(5);
        assertThat(retrieved.losses()).isEqualTo(2);
        assertThat(retrieved.draws()).isEqualTo(1);
        assertThat(retrieved.gamesPlayed()).isEqualTo(8);
        assertThat(retrieved.totalScore()).isEqualTo(1500);
        assertThat(retrieved.totalKills()).isEqualTo(20);
        assertThat(retrieved.currentWinStreak()).isEqualTo(3);
        assertThat(retrieved.perfectGames()).isEqualTo(1);
    }

    @Test
    void testRetrieveEmptyStatsWhenNoneExist() {
        // Act
        PlayerGameStats retrieved = playerStatsJpaAdapter.getStats(playerId, gameId);

        // Assert
        assertThat(retrieved.wins()).isEqualTo(0);
        assertThat(retrieved.losses()).isEqualTo(0);
        assertThat(retrieved.draws()).isEqualTo(0);
        assertThat(retrieved.gamesPlayed()).isEqualTo(0);
        assertThat(retrieved.totalScore()).isEqualTo(0);
        assertThat(retrieved.totalKills()).isEqualTo(0);
        assertThat(retrieved.currentWinStreak()).isEqualTo(0);
        assertThat(retrieved.perfectGames()).isEqualTo(0);
    }

    @Test
    void testUpdateExistingStats() {
        // Arrange
        PlayerGameStats initial = new PlayerGameStats(1, 0, 0, 1, 100, 2, 1, 0);
        playerStatsJpaAdapter.save(playerId, gameId, initial);

        PlayerGameStats updated = new PlayerGameStats(2, 1, 0, 3, 250, 5, 2, 1);
        playerStatsJpaAdapter.save(playerId, gameId, updated);

        // Act
        PlayerGameStats retrieved = playerStatsJpaAdapter.getStats(playerId, gameId);

        // Assert
        assertThat(retrieved.wins()).isEqualTo(2);
        assertThat(retrieved.losses()).isEqualTo(1);
        assertThat(retrieved.gamesPlayed()).isEqualTo(3);
        assertThat(retrieved.totalScore()).isEqualTo(250);
        assertThat(retrieved.totalKills()).isEqualTo(5);
        assertThat(retrieved.currentWinStreak()).isEqualTo(2);
        assertThat(retrieved.perfectGames()).isEqualTo(1);
    }
}
