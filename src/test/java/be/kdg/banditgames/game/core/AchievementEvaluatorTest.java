package be.kdg.banditgames.game.core;

import be.kdg.banditgames.game.domain.Achievement;
import be.kdg.banditgames.game.domain.valueObject.PlayerGameStats;
import be.kdg.banditgames.game.port.out.AchievementEventPublisherPort;
import be.kdg.banditgames.game.port.out.AchievementRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.UUID;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AchievementEvaluatorTest {

    @Mock
    private AchievementEventPublisherPort publisher;

    @Mock
    private AchievementRepositoryPort repository;

    @InjectMocks
    private AchievementEvaluator achievementEvaluator;

    @Test
    void evaluateAchievementsShouldPublishEventWhenCriteriaMet() {
        // Arrange
        UUID playerId = UUID.randomUUID();
        String gameId = "game-123";
        PlayerGameStats stats = new PlayerGameStats(10, 2, 1, 13, 500, 25, 3, 2);

        String criteriaJson = "{\"type\":\"WINS_COUNT\",\"threshold\":5}";
        Achievement achievement = Achievement.create(UUID.randomUUID(), gameId, "Winner", "Get 5 wins", criteriaJson);

        when(repository.findByGameId(gameId)).thenReturn(Collections.singletonList(achievement));

        // Act
        achievementEvaluator.evaluateAchievements(playerId, gameId, stats);

        // Assert
        verify(publisher).publishAchievementUnlocked(playerId, achievement.id(), gameId);
    }

    @Test
    void evaluateAchievementsShouldNotPublishEventWhenCriteriaNotMet() {
        // Arrange
        UUID playerId = UUID.randomUUID();
        String gameId = "game-123";
        PlayerGameStats stats = new PlayerGameStats(3, 2, 1, 6, 200, 10, 1, 0);

        String criteriaJson = "{\"type\":\"WINS_COUNT\",\"threshold\":10}";
        Achievement achievement = Achievement.create(UUID.randomUUID(), gameId, "Master", "Get 10 wins", criteriaJson);

        when(repository.findByGameId(gameId)).thenReturn(Collections.singletonList(achievement));

        // Act
        achievementEvaluator.evaluateAchievements(playerId, gameId, stats);

        // Assert
        verify(publisher, never()).publishAchievementUnlocked(any(), any(), any());
    }

    @Test
    void evaluateAchievementsShouldHandleMultipleAchievements() {
        // Arrange
        UUID playerId = UUID.randomUUID();
        String gameId = "game-123";
        PlayerGameStats stats = new PlayerGameStats(15, 5, 2, 22, 1000, 50, 5, 3);

        Achievement ach1 = Achievement.create(UUID.randomUUID(), gameId, "Wins", "5 wins", "{\"type\":\"WINS_COUNT\",\"threshold\":5}");
        Achievement ach2 = Achievement.create(UUID.randomUUID(), gameId, "Streak", "3 streak", "{\"type\":\"WIN_STREAK\",\"threshold\":3}");
        Achievement ach3 = Achievement.create(UUID.randomUUID(), gameId, "Unattainable", "100 wins", "{\"type\":\"WINS_COUNT\",\"threshold\":100}");

        when(repository.findByGameId(gameId)).thenReturn(Arrays.asList(ach1, ach2, ach3));

        // Act
        achievementEvaluator.evaluateAchievements(playerId, gameId, stats);

        // Assert
        verify(publisher).publishAchievementUnlocked(playerId, ach1.id(), gameId);
        verify(publisher).publishAchievementUnlocked(playerId, ach2.id(), gameId);
        verify(publisher, never()).publishAchievementUnlocked(playerId, ach3.id(), gameId);
    }

    @Test
    void evaluateAchievementsShouldHandleEmptyAchievementList() {
        // Arrange
        UUID playerId = UUID.randomUUID();
        String gameId = "game-123";
        PlayerGameStats stats = PlayerGameStats.empty();

        when(repository.findByGameId(gameId)).thenReturn(Collections.emptyList());

        // Act
        achievementEvaluator.evaluateAchievements(playerId, gameId, stats);

        // Assert
        verify(publisher, never()).publishAchievementUnlocked(any(), any(), any());
    }
}
