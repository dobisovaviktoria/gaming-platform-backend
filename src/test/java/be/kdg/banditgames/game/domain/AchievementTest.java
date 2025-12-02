package be.kdg.banditgames.game.domain;

import be.kdg.banditgames.game.domain.valueObject.PlayerGameStats;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class AchievementTest {

    @Test
    void createShouldCreateAchievementWithCriteria() {
        // Arrange
        UUID id = UUID.randomUUID();
        String gameId = "game-123";
        String criteriaJson = "{\"type\":\"WINS_COUNT\",\"threshold\":5}";

        // Act
        Achievement achievement = Achievement.create(
                id, gameId, "Winner", "Get 5 wins", criteriaJson
        );

        // Assert
        assertThat(achievement.id()).isEqualTo(id);
        assertThat(achievement.gameId()).isEqualTo(gameId);
        assertThat(achievement.name()).isEqualTo("Winner");
        assertThat(achievement.description()).isEqualTo("Get 5 wins");
        assertThat(achievement.getCriteriaObject()).isNotNull();
    }

    @Test
    void createShouldGenerateIdWhenNull() {
        // Arrange
        String criteriaJson = "{\"type\":\"WINS_COUNT\",\"threshold\":5}";

        // Act
        Achievement achievement = Achievement.create(
                null, "game-123", "Winner", "Get 5 wins", criteriaJson
        );

        // Assert
        assertThat(achievement.id()).isNotNull();
    }

    @Test
    void meetsCriteriaShouldReturnTrueWhenCriteriaMet() {
        // Arrange
        String criteriaJson = "{\"type\":\"WINS_COUNT\",\"threshold\":5}";
        Achievement achievement = Achievement.create(
                UUID.randomUUID(), "game-123", "Winner", "Get 5 wins", criteriaJson
        );
        PlayerGameStats stats = new PlayerGameStats(10, 2, 1, 13, 500, 25, 3, 2);

        // Act
        boolean result = achievement.meetsCriteria(stats);

        // Assert
        assertThat(result).isTrue();
    }

    @Test
    void meetsCriteriaShouldReturnFalseWhenCriteriaNotMet() {
        // Arrange
        String criteriaJson = "{\"type\":\"WINS_COUNT\",\"threshold\":20}";
        Achievement achievement = Achievement.create(
                UUID.randomUUID(), "game-123", "Master", "Get 20 wins", criteriaJson
        );
        PlayerGameStats stats = new PlayerGameStats(10, 2, 1, 13, 500, 25, 3, 2);

        // Act
        boolean result = achievement.meetsCriteria(stats);

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    void criteriaShouldReturnJsonString() {
        // Arrange
        String criteriaJson = "{\"type\":\"WINS_COUNT\",\"threshold\":5}";
        Achievement achievement = Achievement.create(
                UUID.randomUUID(), "game-123", "Winner", "Get 5 wins", criteriaJson
        );

        // Act
        String result = achievement.criteria();

        // Assert
        assertThat(result).contains("WINS_COUNT");
        assertThat(result).contains("5");
    }
}