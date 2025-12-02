package be.kdg.banditgames.game.domain.valueObject;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PlayerGameStatsTest {

    @Test
    void emptyShouldCreateStatsWithZeroValues() {
        // Act
        PlayerGameStats stats = PlayerGameStats.empty();

        // Assert
        assertThat(stats.wins()).isZero();
        assertThat(stats.losses()).isZero();
        assertThat(stats.draws()).isZero();
        assertThat(stats.gamesPlayed()).isZero();
        assertThat(stats.totalScore()).isZero();
        assertThat(stats.totalKills()).isZero();
        assertThat(stats.currentWinStreak()).isZero();
        assertThat(stats.perfectGames()).isZero();
    }

    @Test
    void withWinShouldIncrementWinAndStats() {
        // Arrange
        PlayerGameStats stats = PlayerGameStats.empty();

        // Act
        PlayerGameStats updated = stats.withWin(100, 5, false);

        // Assert
        assertThat(updated.wins()).isEqualTo(1);
        assertThat(updated.gamesPlayed()).isEqualTo(1);
        assertThat(updated.totalScore()).isEqualTo(100);
        assertThat(updated.totalKills()).isEqualTo(5);
        assertThat(updated.currentWinStreak()).isEqualTo(1);
        assertThat(updated.perfectGames()).isZero();
    }

    @Test
    void withWinShouldIncrementPerfectGamesWhenPerfect() {
        // Arrange
        PlayerGameStats stats = PlayerGameStats.empty();

        // Act
        PlayerGameStats updated = stats.withWin(150, 10, true);

        // Assert
        assertThat(updated.perfectGames()).isEqualTo(1);
    }

    @Test
    void withWinShouldMaintainWinStreak() {
        // Arrange
        PlayerGameStats stats = new PlayerGameStats(2, 1, 0, 3, 200, 15, 2, 0);

        // Act
        PlayerGameStats updated = stats.withWin(100, 5, false);

        // Assert
        assertThat(updated.currentWinStreak()).isEqualTo(3);
    }

    @Test
    void withLossShouldIncrementLossAndResetStreak() {
        // Arrange
        PlayerGameStats stats = new PlayerGameStats(3, 1, 0, 4, 300, 20, 3, 1);

        // Act
        PlayerGameStats updated = stats.withLoss();

        // Assert
        assertThat(updated.losses()).isEqualTo(2);
        assertThat(updated.gamesPlayed()).isEqualTo(5);
        assertThat(updated.currentWinStreak()).isZero();
        assertThat(updated.totalScore()).isEqualTo(300); // unchanged
    }

    @Test
    void withDrawShouldIncrementDrawAndResetStreak() {
        // Arrange
        PlayerGameStats stats = new PlayerGameStats(3, 1, 1, 5, 300, 20, 2, 1);

        // Act
        PlayerGameStats updated = stats.withDraw();

        // Assert
        assertThat(updated.draws()).isEqualTo(2);
        assertThat(updated.gamesPlayed()).isEqualTo(6);
        assertThat(updated.currentWinStreak()).isZero();
    }

    @Test
    void getWinRateShouldCalculateCorrectly() {
        // Arrange
        PlayerGameStats stats = new PlayerGameStats(7, 3, 0, 10, 700, 50, 2, 1);

        // Act
        double winRate = stats.getWinRate();

        // Assert
        assertThat(winRate).isEqualTo(70.0);
    }

    @Test
    void getWinRateShouldReturnZeroWhenNoGamesPlayed() {
        // Arrange
        PlayerGameStats stats = PlayerGameStats.empty();

        // Act
        double winRate = stats.getWinRate();

        // Assert
        assertThat(winRate).isZero();
    }

    @Test
    void getLossRateShouldCalculateCorrectly() {
        // Arrange
        PlayerGameStats stats = new PlayerGameStats(6, 4, 0, 10, 600, 40, 1, 0);

        // Act
        double lossRate = stats.getLossRate();

        // Assert
        assertThat(lossRate).isEqualTo(40.0);
    }

    @Test
    void getDrawRateShouldCalculateCorrectly() {
        // Arrange
        PlayerGameStats stats = new PlayerGameStats(5, 3, 2, 10, 500, 30, 1, 0);

        // Act
        double drawRate = stats.getDrawRate();

        // Assert
        assertThat(drawRate).isEqualTo(20.0);
    }

    @Test
    void getAverageScoreShouldCalculateCorrectly() {
        // Arrange
        PlayerGameStats stats = new PlayerGameStats(5, 3, 2, 10, 500, 30, 1, 0);

        // Act
        int avgScore = stats.getAverageScore();

        // Assert
        assertThat(avgScore).isEqualTo(50);
    }

    @Test
    void getAverageScoreShouldReturnZeroWhenNoGamesPlayed() {
        // Arrange
        PlayerGameStats stats = PlayerGameStats.empty();

        // Act
        int avgScore = stats.getAverageScore();

        // Assert
        assertThat(avgScore).isZero();
    }
}