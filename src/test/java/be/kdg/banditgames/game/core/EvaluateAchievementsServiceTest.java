package be.kdg.banditgames.game.core;

import be.kdg.banditgames.game.domain.Achievement;
import be.kdg.banditgames.game.domain.valueobject.GameId;
import be.kdg.banditgames.game.port.in.commands.EvaluateAchievementsCommand;
import be.kdg.banditgames.game.port.out.LoadAchievementPort;
import be.kdg.banditgames.game.port.out.PublishAchievementUnlockedPort;
import be.kdg.banditgames.player.domain.PlayerGameStats;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EvaluateAchievementsServiceTest {

    @Mock
    private LoadAchievementPort loadAchievementPort;

    @Mock
    private PublishAchievementUnlockedPort publishAchievementUnlockedPort;

    @InjectMocks
    private EvaluateAchievementsService sut;

    @Test
    void shouldPublishEventWhenCriteriaMet() {
        //Arrange
        UUID playerId = UUID.randomUUID();
        UUID gameId = UUID.randomUUID();
        PlayerGameStats stats = new PlayerGameStats(UUID.randomUUID(), PlayerId.fromString(playerId.toString()), GameId.fromString(gameId.toString()), 10, 5, 100, 20, 3, 1, 0, 0);

        Achievement achievement = Achievement.create(
                UUID.randomUUID(),
                new GameId(gameId),
                "Winner",
                "Win 5 games",
                "{\"type\":\"WINS_COUNT\",\"threshold\":5}"
        );

        when(loadAchievementPort.findByGameId(gameId)).thenReturn(List.of(achievement));

        EvaluateAchievementsCommand command = new EvaluateAchievementsCommand(playerId, gameId, stats);

        //Act
        sut.evaluateAchievements(command);

        //Assert
        verify(loadAchievementPort, times(1)).findByGameId(gameId);
        verify(publishAchievementUnlockedPort, times(1))
                .publishAchievementUnlocked(eq(playerId), eq(achievement.id()), eq(gameId));
    }

    @Test
    void shouldNotPublishEventWhenCriteriaNotMet() {
        //Arrange
        UUID playerId = UUID.randomUUID();
        UUID gameId = UUID.randomUUID();
        PlayerGameStats stats = new PlayerGameStats(UUID.randomUUID(), PlayerId.fromString(playerId.toString()), GameId.fromString(gameId.toString()), 5, 5, 100, 20, 3, 1, 0, 0);

        Achievement achievement = Achievement.create(
                UUID.randomUUID(),
                new GameId(gameId),
                "Master",
                "Win 10 games",
                "{\"type\":\"WINS_COUNT\",\"threshold\":10}"
        );

        when(loadAchievementPort.findByGameId(gameId)).thenReturn(List.of(achievement));

        EvaluateAchievementsCommand command = new EvaluateAchievementsCommand(playerId, gameId, stats);

        //Act
        sut.evaluateAchievements(command);

        //Assert
        verify(loadAchievementPort, times(1)).findByGameId(gameId);
        verify(publishAchievementUnlockedPort, never())
                .publishAchievementUnlocked(any(), any(), any());
    }

    @Test
    void shouldPublishMultipleEventsWhenMultipleCriteriaMet() {
        //Arrange
        UUID playerId = UUID.randomUUID();
        UUID gameId = UUID.randomUUID();
        PlayerGameStats stats = new PlayerGameStats(UUID.randomUUID(), PlayerId.fromString(playerId.toString()), GameId.fromString(gameId.toString()), 10, 5, 100, 20, 3, 1, 0, 0);

        Achievement achievement1 = Achievement.create(
                UUID.randomUUID(),
                new GameId(gameId),
                "Winner",
                "Win 5 games",
                "{\"type\":\"WINS_COUNT\",\"threshold\":5}"
        );

        Achievement achievement2 = Achievement.create(
                UUID.randomUUID(),
                new GameId(gameId),
                "Veteran",
                "Play 15 games",
                "{\"type\":\"GAMES_PLAYED\",\"threshold\":15}"
        );

        when(loadAchievementPort.findByGameId(gameId)).thenReturn(List.of(achievement1, achievement2));

        EvaluateAchievementsCommand command = new EvaluateAchievementsCommand(playerId, gameId, stats);

        //Act
        sut.evaluateAchievements(command);

        //Assert
        verify(loadAchievementPort, times(1)).findByGameId(gameId);
        verify(publishAchievementUnlockedPort, times(2))
                .publishAchievementUnlocked(any(), any(), any());
    }

    @Test
    void shouldNotPublishWhenNoAchievementsExist() {
        //Arrange
        UUID playerId = UUID.randomUUID();
        UUID gameId = UUID.randomUUID();
        PlayerGameStats stats = new PlayerGameStats(UUID.randomUUID(), PlayerId.fromString(playerId.toString()), GameId.fromString(gameId.toString()), 10, 5, 100, 20, 3, 1, 0, 0);

        when(loadAchievementPort.findByGameId(gameId)).thenReturn(List.of());

        EvaluateAchievementsCommand command = new EvaluateAchievementsCommand(playerId, gameId, stats);

        //Act
        sut.evaluateAchievements(command);

        //Assert
        verify(loadAchievementPort, times(1)).findByGameId(gameId);
        verify(publishAchievementUnlockedPort, never())
                .publishAchievementUnlocked(any(), any(), any());
    }
}