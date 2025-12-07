package be.kdg.banditgames.player.core;

import be.kdg.banditgames.player.domain.PlayerGameStats;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.player.port.out.LoadPlayerStatsPort;
import be.kdg.banditgames.player.port.out.SavePlayerStatsPort;
import be.kdg.banditgames.game.domain.valueobject.GameId;
import be.kdg.banditgames.game.port.in.EvaluateAchievementsUseCase;
import be.kdg.banditgames.messaging.GameCompletionMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlayerStatsUseCaseImplTest {

    @Mock
    private LoadPlayerStatsPort loadStatsPort;

    @Mock
    private SavePlayerStatsPort saveStatsPort;

    @Mock
    private EvaluateAchievementsUseCase evaluateAchievements;

    private PlayerStatsUseCaseImpl sut;

    @BeforeEach
    void setUp() {
        sut = new PlayerStatsUseCaseImpl(loadStatsPort, saveStatsPort, evaluateAchievements);
    }

    @Test
    void shouldRecordWinForWinner() {
        // Arrange
        UUID gameId = UUID.randomUUID();
        UUID winnerId = UUID.randomUUID();
        UUID loserId = UUID.randomUUID();

        Map<String, Object> winnerStatsMap = new HashMap<>();
        winnerStatsMap.put("score", 100);
        winnerStatsMap.put("kills", 5);
        winnerStatsMap.put("isPerfect", false);

        GameCompletionMessage message = new GameCompletionMessage(
                UUID.randomUUID().toString(),
                gameId.toString(),
                winnerId.toString(),
                loserId.toString(),
                winnerId.toString(),
                loserId.toString(),
                false,
                winnerStatsMap,
                LocalDateTime.now().toString()
        );

        PlayerId winnerPlayerId = PlayerId.fromString(winnerId.toString());
        PlayerId loserPlayerId = PlayerId.fromString(loserId.toString());
        GameId gameIdObj = new GameId(gameId);

        PlayerGameStats winnerExistingStats = PlayerGameStats.empty(winnerPlayerId, gameIdObj);
        PlayerGameStats loserExistingStats = PlayerGameStats.empty(loserPlayerId, gameIdObj);

        when(loadStatsPort.findStats(winnerId, gameId.toString())).thenReturn(winnerExistingStats);
        when(loadStatsPort.findStats(loserId, gameId.toString())).thenReturn(loserExistingStats);
        when(saveStatsPort.save(any(PlayerGameStats.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        sut.recordGameCompletion(message);

        // Assert
        verify(loadStatsPort, times(2)).findStats(any(UUID.class), anyString());
        verify(saveStatsPort, times(2)).save(any(PlayerGameStats.class));
        verify(evaluateAchievements, times(1)).evaluateAchievements(any());
    }

    @Test
    void shouldRecordDraw() {
        // Arrange
        UUID gameId = UUID.randomUUID();
        UUID playerXId = UUID.randomUUID();
        UUID playerOId = UUID.randomUUID();

        Map<String, Object> drawStats = new HashMap<>();
        drawStats.put("score", 0);
        drawStats.put("kills", 0);
        drawStats.put("isPerfect", false);

        GameCompletionMessage message = new GameCompletionMessage(
                UUID.randomUUID().toString(),
                gameId.toString(),
                playerXId.toString(),
                playerOId.toString(),
                playerXId.toString(),
                playerOId.toString(),
                false,
                drawStats,
                LocalDateTime.now().toString()
        );

        PlayerId playerXPlayerId = PlayerId.fromString(playerXId.toString());
        PlayerId playerOPlayerId = PlayerId.fromString(playerOId.toString());
        GameId gameIdObj = new GameId(gameId);

        PlayerGameStats statsX = PlayerGameStats.empty(playerXPlayerId, gameIdObj);
        PlayerGameStats statsO = PlayerGameStats.empty(playerOPlayerId, gameIdObj);

        when(loadStatsPort.findStats(playerXId, gameId.toString())).thenReturn(statsX);
        when(loadStatsPort.findStats(playerOId, gameId.toString())).thenReturn(statsO);
        when(saveStatsPort.save(any(PlayerGameStats.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        sut.recordGameCompletion(message);

        // Assert
        verify(saveStatsPort, times(2)).save(any(PlayerGameStats.class));
        verify(evaluateAchievements, times(1)).evaluateAchievements(any());
    }

    @Test
    void shouldGetStats() {
        // Arrange
        UUID playerId = UUID.randomUUID();
        String gameId = UUID.randomUUID().toString();

        PlayerId playerIdObj = PlayerId.fromString(playerId.toString());
        GameId gameIdObj = new GameId(UUID.fromString(gameId));
        PlayerGameStats stats = PlayerGameStats.empty(playerIdObj, gameIdObj);

        when(loadStatsPort.findStats(playerId, gameId)).thenReturn(stats);

        // Act
        PlayerGameStats result = sut.getStats(playerId, gameId);

        // Assert
        assertNotNull(result);
        assertEquals(0, result.wins());
        verify(loadStatsPort, times(1)).findStats(playerId, gameId);
    }
}