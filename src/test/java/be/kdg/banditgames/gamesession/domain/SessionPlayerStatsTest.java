package be.kdg.banditgames.gamesession.domain;

import be.kdg.banditgames.gamesession.domain.valueobject.SessionPlayerStats;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SessionPlayerStatsTest {

    @Test
    void initialShouldCreateZeroStats() {
        // Act
        SessionPlayerStats stats = SessionPlayerStats.initial();

        // Assert
        assertThat(stats.score()).isZero();
        assertThat(stats.kills()).isZero();
    }

    @Test
    void addScoreShouldIncrementScore() {
        // Arrange
        SessionPlayerStats stats = SessionPlayerStats.initial();

        // Act
        SessionPlayerStats updated = stats.addScore(100);

        // Assert
        assertThat(updated.score()).isEqualTo(100);
        assertThat(updated.kills()).isZero();
    }

    @Test
    void addKillsShouldIncrementKills() {
        // Arrange
        SessionPlayerStats stats = SessionPlayerStats.initial();

        // Act
        SessionPlayerStats updated = stats.addKills(5);

        // Assert
        assertThat(updated.score()).isZero();
        assertThat(updated.kills()).isEqualTo(5);
    }

    @Test
    void addScoreShouldBeImmutable() {
        // Arrange
        SessionPlayerStats original = new SessionPlayerStats(100, 5);

        // Act
        SessionPlayerStats updated = original.addScore(50);

        // Assert
        assertThat(original.score()).isEqualTo(100);
        assertThat(updated.score()).isEqualTo(150);
    }

    @Test
    void addKillsShouldBeImmutable() {
        // Arrange
        SessionPlayerStats original = new SessionPlayerStats(100, 5);

        // Act
        SessionPlayerStats updated = original.addKills(3);

        // Assert
        assertThat(original.kills()).isEqualTo(5);
        assertThat(updated.kills()).isEqualTo(8);
    }
}