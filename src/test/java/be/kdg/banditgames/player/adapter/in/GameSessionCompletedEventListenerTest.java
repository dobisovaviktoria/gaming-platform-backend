package be.kdg.banditgames.player.adapter.in;

import be.kdg.banditgames.game.domain.valueObject.PlayerGameStats;
import be.kdg.banditgames.game.port.in.EvaluateAchievementsUseCase;
import be.kdg.banditgames.gamesession.domain.event.GameSessionCompletedEvent;
import be.kdg.banditgames.player.port.out.PlayerStatsRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameSessionCompletedEventListenerTest {

    @Mock
    private PlayerStatsRepositoryPort statsRepo;

    @Mock
    private EvaluateAchievementsUseCase evaluateAchievements;

    @InjectMocks
    private GameSessionCompletedEventListener listener;

    @Test
    void handleShouldUpdateStatsAndEvaluateAchievements() {
        // Arrange
        UUID winnerId = UUID.randomUUID();
        String gameId = "game-123";

        Map<String, Object> winnerStats = new HashMap<>();
        winnerStats.put("score", 150);
        winnerStats.put("kills", 10);
        winnerStats.put("isPerfect", true);

        GameSessionCompletedEvent event = new GameSessionCompletedEvent(
                UUID.randomUUID(),
                gameId,
                winnerId,
                winnerStats,
                LocalDateTime.now()
        );

        PlayerGameStats currentStats = PlayerGameStats.empty();
        when(statsRepo.getStats(winnerId, gameId)).thenReturn(currentStats);

        // Act
        listener.handle(event);

        // Assert
        ArgumentCaptor<PlayerGameStats> statsCaptor = ArgumentCaptor.forClass(PlayerGameStats.class);
        verify(statsRepo).saveStats(eq(winnerId), eq(gameId), statsCaptor.capture());

        PlayerGameStats savedStats = statsCaptor.getValue();
        assertThat(savedStats.wins()).isEqualTo(1);
        assertThat(savedStats.totalScore()).isEqualTo(150);
        assertThat(savedStats.totalKills()).isEqualTo(10);
        assertThat(savedStats.perfectGames()).isEqualTo(1);

        verify(evaluateAchievements).evaluateAchievements(eq(winnerId), eq(gameId), any());
    }
}