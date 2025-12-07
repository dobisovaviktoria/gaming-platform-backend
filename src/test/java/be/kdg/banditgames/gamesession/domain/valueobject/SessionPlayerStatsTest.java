package be.kdg.banditgames.gamesession.domain.valueobject;

import be.kdg.banditgames.gamesession.domain.exceptions.InvalidStatsException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SessionPlayerStatsTest {

    @Test
    void shouldCreateInitialStats() {
        //Arrange & Act
        SessionPlayerStats stats = SessionPlayerStats.initial();

        //Assert
        assertEquals(0, stats.score());
        assertEquals(0, stats.kills());
    }

    @Test
    void shouldCreateStatsWithValidValues() {
        //Arrange
        int score = 100;
        int kills = 5;

        //Act
        SessionPlayerStats stats = new SessionPlayerStats(score, kills);

        //Assert
        assertEquals(100, stats.score());
        assertEquals(5, stats.kills());
    }

    @Test
    void shouldNotCreateStatsWithNegativeScore() {
        //Arrange
        int score = -10;
        int kills = 5;

        //Act & Assert
        assertThrows(InvalidStatsException.class, () ->
                new SessionPlayerStats(score, kills)
        );
    }

    @Test
    void shouldNotCreateStatsWithNegativeKills() {
        //Arrange
        int score = 100;
        int kills = -5;

        //Act & Assert
        assertThrows(InvalidStatsException.class, () ->
                new SessionPlayerStats(score, kills)
        );
    }

    @Test
    void shouldAddScore() {
        //Arrange
        SessionPlayerStats stats = new SessionPlayerStats(50, 3);

        //Act
        SessionPlayerStats updated = stats.addScore(30);

        //Assert
        assertEquals(80, updated.score());
        assertEquals(3, updated.kills());
    }

    @Test
    void shouldNotAddNegativeScore() {
        //Arrange
        SessionPlayerStats stats = new SessionPlayerStats(50, 3);

        //Act & Assert
        assertThrows(InvalidStatsException.class, () -> stats.addScore(-10));
    }

    @Test
    void shouldAddKills() {
        //Arrange
        SessionPlayerStats stats = new SessionPlayerStats(50, 3);

        //Act
        SessionPlayerStats updated = stats.addKills(2);

        //Assert
        assertEquals(50, updated.score());
        assertEquals(5, updated.kills());
    }

    @Test
    void shouldNotAddNegativeKills() {
        //Arrange
        SessionPlayerStats stats = new SessionPlayerStats(50, 3);

        //Act & Assert
        assertThrows(InvalidStatsException.class, () -> stats.addKills(-2));
    }

    @Test
    void shouldChainScoreAndKillsAddition() {
        //Arrange
        SessionPlayerStats stats = SessionPlayerStats.initial();

        //Act
        SessionPlayerStats updated = stats.addScore(100).addKills(5);

        //Assert
        assertEquals(100, updated.score());
        assertEquals(5, updated.kills());
    }
}
