package be.kdg.banditgames.game.domain.valueObject;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AchievementCriteriaTest {

    @Test
    void isMetShouldReturnTrueForWinsCountCriteria() {
        // Arrange
        String json = "{\"type\":\"WINS_COUNT\",\"threshold\":5}";
        AchievementCriteria criteria = AchievementCriteria.fromJson(json);
        PlayerGameStats stats = new PlayerGameStats(10, 2, 1, 13, 500, 25, 3, 2);

        // Act & Assert
        assertThat(criteria.isMet(stats)).isTrue();
    }

    @Test
    void isMetShouldReturnFalseForWinsCountCriteriaWhenNotMet() {
        // Arrange
        String json = "{\"type\":\"WINS_COUNT\",\"threshold\":20}";
        AchievementCriteria criteria = AchievementCriteria.fromJson(json);
        PlayerGameStats stats = new PlayerGameStats(10, 2, 1, 13, 500, 25, 3, 2);

        // Act & Assert
        assertThat(criteria.isMet(stats)).isFalse();
    }

    @Test
    void isMetShouldReturnTrueForGamesPlayedCriteria() {
        // Arrange
        String json = "{\"type\":\"GAMES_PLAYED\",\"threshold\":10}";
        AchievementCriteria criteria = AchievementCriteria.fromJson(json);
        PlayerGameStats stats = new PlayerGameStats(5, 3, 2, 10, 500, 25, 3, 2);

        // Act & Assert
        assertThat(criteria.isMet(stats)).isTrue();
    }

    @Test
    void isMetShouldReturnTrueForScoreThreshold() {
        // Arrange
        String json = "{\"type\":\"SCORE_THRESHOLD\",\"threshold\":1000}";
        AchievementCriteria criteria = AchievementCriteria.fromJson(json);
        PlayerGameStats stats = new PlayerGameStats(10, 2, 1, 13, 1500, 25, 3, 2);

        // Act & Assert
        assertThat(criteria.isMet(stats)).isTrue();
    }

    @Test
    void isMetShouldReturnTrueForPerfectGame() {
        // Arrange
        String json = "{\"type\":\"PERFECT_GAME\",\"threshold\":1}";
        AchievementCriteria criteria = AchievementCriteria.fromJson(json);
        PlayerGameStats stats = new PlayerGameStats(10, 2, 1, 13, 500, 25, 3, 5);

        // Act & Assert
        assertThat(criteria.isMet(stats)).isTrue();
    }

    @Test
    void isMetShouldReturnFalseForPerfectGameWhenNoPerfectGames() {
        // Arrange
        String json = "{\"type\":\"PERFECT_GAME\",\"threshold\":1}";
        AchievementCriteria criteria = AchievementCriteria.fromJson(json);
        PlayerGameStats stats = new PlayerGameStats(10, 2, 1, 13, 500, 25, 3, 0);

        // Act & Assert
        assertThat(criteria.isMet(stats)).isFalse();
    }

    @Test
    void isMetShouldReturnTrueForWinStreak() {
        // Arrange
        String json = "{\"type\":\"WIN_STREAK\",\"threshold\":5}";
        AchievementCriteria criteria = AchievementCriteria.fromJson(json);
        PlayerGameStats stats = new PlayerGameStats(10, 2, 1, 13, 500, 25, 7, 2);

        // Act & Assert
        assertThat(criteria.isMet(stats)).isTrue();
    }

    @Test
    void fromJsonShouldThrowExceptionForInvalidJson() {
        // Arrange
        String invalidJson = "not-valid-json";

        // Act & Assert
        assertThatThrownBy(() -> AchievementCriteria.fromJson(invalidJson))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid criteria JSON");
    }

    @Test
    void toJsonShouldSerializeCorrectly() {
        // Arrange
        String json = "{\"type\":\"WINS_COUNT\",\"threshold\":10}";
        AchievementCriteria criteria = AchievementCriteria.fromJson(json);

        // Act
        String serialized = criteria.toJson();

        // Assert
        assertThat(serialized).contains("WINS_COUNT");
        assertThat(serialized).contains("10");
    }
}