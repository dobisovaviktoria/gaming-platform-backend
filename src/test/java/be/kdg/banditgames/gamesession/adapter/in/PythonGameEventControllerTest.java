package be.kdg.banditgames.gamesession.adapter.in;

import be.kdg.banditgames.game.domain.valueObject.PlayerGameStats;
import be.kdg.banditgames.game.port.in.EvaluateAchievementsUseCase;
import be.kdg.banditgames.gamesession.domain.event.PythonGameCompleteEvent;
import be.kdg.banditgames.player.port.out.PlayerStatsRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PythonGameEventControllerTest {

    @Mock
    private PlayerStatsRepositoryPort statsRepo;

    @Mock
    private EvaluateAchievementsUseCase evaluateAchievements;

    @InjectMocks
    private PythonGameEventController pythonGameEventController;

    @Test
    void handlePythonGameCompleteShouldHandleWin() {
        // Arrange
        UUID winnerId = UUID.randomUUID();
        UUID loserId = UUID.randomUUID();
        String gameId = "game-123";

        Map<String, Object> winnerStats = new HashMap<>();
        winnerStats.put("score", 100);
        winnerStats.put("kills", 5);
        winnerStats.put("isPerfect", true);

        PythonGameCompleteEvent event = new PythonGameCompleteEvent(
                "python-game-1",
                gameId,
                winnerId,
                loserId,
                winnerId,
                loserId,
                false,
                winnerStats,
                "2024-01-01T10:00:00"
        );

        PlayerGameStats currentStats = PlayerGameStats.empty();
        when(statsRepo.getStats(winnerId, gameId)).thenReturn(currentStats);
        when(statsRepo.getStats(loserId, gameId)).thenReturn(currentStats);

        // Act
        ResponseEntity<Void> response = pythonGameEventController.handlePythonGameComplete(event);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(statsRepo).saveStats(eq(winnerId), eq(gameId), any(PlayerGameStats.class));
        verify(statsRepo).saveStats(eq(loserId), eq(gameId), any(PlayerGameStats.class));
        verify(evaluateAchievements).evaluateAchievements(eq(winnerId), eq(gameId), any());
    }

    @Test
    void handlePythonGameCompleteShouldHandleDraw() {
        // Arrange
        UUID playerX = UUID.randomUUID();
        UUID playerO = UUID.randomUUID();
        String gameId = "game-123";

        PythonGameCompleteEvent event = new PythonGameCompleteEvent(
                "python-game-1",
                gameId,
                playerX,
                playerO,
                null,
                null,
                true,
                new HashMap<>(),
                "2024-01-01T10:00:00"
        );

        PlayerGameStats currentStats = PlayerGameStats.empty();
        when(statsRepo.getStats(playerX, gameId)).thenReturn(currentStats);
        when(statsRepo.getStats(playerO, gameId)).thenReturn(currentStats);

        // Act
        ResponseEntity<Void> response = pythonGameEventController.handlePythonGameComplete(event);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(statsRepo).saveStats(eq(playerX), eq(gameId), any(PlayerGameStats.class));
        verify(statsRepo).saveStats(eq(playerO), eq(gameId), any(PlayerGameStats.class));
        verify(evaluateAchievements, never()).evaluateAchievements(any(), any(), any());
    }

    @Test
    void handlePythonGameCompleteShouldReturn500OnException() {
        // Arrange
        UUID winnerId = UUID.randomUUID();
        UUID loserId = UUID.randomUUID();
        String gameId = "game-123";

        Map<String, Object> winnerStats = new HashMap<>();
        winnerStats.put("score", 100);
        winnerStats.put("kills", 5);
        winnerStats.put("isPerfect", false);

        PythonGameCompleteEvent event = new PythonGameCompleteEvent(
                "python-game-1",
                gameId,
                winnerId,
                loserId,
                winnerId,
                loserId,
                false,
                winnerStats,
                "2024-01-01T10:00:00"
        );

        when(statsRepo.getStats(winnerId, gameId))
                .thenThrow(new RuntimeException("Database error"));

        // Act
        ResponseEntity<Void> response = pythonGameEventController.handlePythonGameComplete(event);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    }
}