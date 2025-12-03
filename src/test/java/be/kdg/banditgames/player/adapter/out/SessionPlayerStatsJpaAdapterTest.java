package be.kdg.banditgames.player.adapter.out;

import be.kdg.banditgames.player.domain.PlayerGameStats;
import be.kdg.banditgames.player.adapter.out.playerStats.PlayerStatsRepository;
import be.kdg.banditgames.player.adapter.out.playerStats.PlayerStatsJpaAdapter;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class SessionPlayerStatsJpaAdapterTest {

    private final PlayerStatsRepository repo = mock(PlayerStatsRepository.class);
    private final PlayerStatsJpaAdapter adapter = new PlayerStatsJpaAdapter(repo);

    @Test
    void getStatsShouldReturnEmptyStatsIfNotFound() {
        // Arrange
        UUID playerId = UUID.randomUUID();
        String gameId = "game1";
        when(repo.findByPlayerIdAndGameId(playerId, gameId)).thenReturn(Optional.empty());

        // Act
        PlayerGameStats stats = adapter.getStats(playerId, gameId);

        // Assert
        assertThat(stats.gamesPlayed()).isZero();
    }

    @Test
    void saveStatsShouldPersist() {
        // Arrange
        UUID playerId = UUID.randomUUID();
        String gameId = "game1";
        PlayerGameStats stats = PlayerGameStats.empty();

        // Act
        adapter.save(playerId, gameId, stats);

        // Assert
        verify(repo).save(any());
    }
}