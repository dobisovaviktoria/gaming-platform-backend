package be.kdg.banditgames.game.domain;

import be.kdg.banditgames.player.domain.PlayerGameStats;
import be.kdg.banditgames.game.domain.valueobject.GameId;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AchievementTest {

    @Test
    void shouldCreateAchievementWithWinsCriteria() {
        //Arrange
        UUID id = UUID.randomUUID();
        GameId gameId = GameId.generate();
        String name = "Winner";
        String description = "Win 5 games";
        String criteriaJson = "{\"type\":\"WINS_COUNT\",\"threshold\":5}";

        //Act
        Achievement achievement = Achievement.create(id, gameId, name, description, criteriaJson);

        //Assert
        assertNotNull(achievement);
        assertEquals(id, achievement.id());
        assertEquals(gameId, achievement.gameId());
        assertEquals(name, achievement.name());
        assertEquals(description, achievement.description());
    }

    @Test
    void shouldMeetWinsCriteria() {
        //Arrange
        UUID id = UUID.randomUUID();
        PlayerId playerId= PlayerId.generate();
        GameId gameId = GameId.generate();
        String criteriaJson = "{\"type\":\"WINS_COUNT\",\"threshold\":5}";
        Achievement achievement = Achievement.create(id, gameId, "Winner", "Win 5 games", criteriaJson);
        PlayerGameStats stats = new PlayerGameStats(id, playerId, gameId, 10, 5, 100, 50, 3, 1, 2, 5);

        //Act
        boolean meets = achievement.meetsCriteria(stats);

        //Assert
        assertTrue(meets);
    }

    @Test
    void shouldNotMeetWinsCriteria() {
        //Arrange
        UUID id = UUID.randomUUID();
        PlayerId playerId= PlayerId.generate();
        GameId gameId = GameId.generate();
        String criteriaJson = "{\"type\":\"WINS_COUNT\",\"threshold\":10}";
        Achievement achievement = Achievement.create(id, gameId, "Master", "Win 10 games", criteriaJson);
        PlayerGameStats stats = new PlayerGameStats(id, playerId, gameId, 5, 5, 100, 50, 3, 1, 2, 5);
        //Act
        boolean meets = achievement.meetsCriteria(stats);

        //Assert
        assertFalse(meets);
    }

    @Test
    void shouldMeetGamesPlayedCriteria() {
        //Arrange
        UUID id = UUID.randomUUID();
        PlayerId playerId= PlayerId.generate();
        GameId gameId = GameId.generate();
        String criteriaJson = "{\"type\":\"GAMES_PLAYED\",\"threshold\":10}";
        Achievement achievement = Achievement.create(id, gameId, "Veteran", "Play 10 games", criteriaJson);
        PlayerGameStats stats = new PlayerGameStats(id, playerId, gameId, 10, 5, 100, 50, 3, 1, 2, 5);
        //Act
        boolean meets = achievement.meetsCriteria(stats);

        //Assert
        assertTrue(meets);
    }

    @Test
    void shouldMeetScoreThresholdCriteria() {
        //Arrange
        UUID id = UUID.randomUUID();
        GameId gameId = GameId.generate();
        PlayerId playerId= PlayerId.generate();
        String criteriaJson = "{\"type\":\"SCORE_THRESHOLD\",\"threshold\":1000}";
        Achievement achievement = Achievement.create(id, gameId, "High Scorer", "Score 1000 points", criteriaJson);
        PlayerGameStats stats = new PlayerGameStats(id, playerId, gameId, 10, 5, 100, 50, 3000, 1, 2, 5);
        //Act
        boolean meets = achievement.meetsCriteria(stats);

        //Assert
        assertTrue(meets);
    }

    @Test
    void shouldMeetKillsCountCriteria() {
        //Arrange
        UUID id = UUID.randomUUID();
        GameId gameId = GameId.generate();
        PlayerId playerId= PlayerId.generate();
        String criteriaJson = "{\"type\":\"KILLS_COUNT\",\"threshold\":100}";
        Achievement achievement = Achievement.create(id, gameId, "Hunter", "Get 100 kills", criteriaJson);
        PlayerGameStats stats = new PlayerGameStats(id, playerId, gameId, 10, 5, 100, 50, 3, 100, 2, 5);
        //Act
        boolean meets = achievement.meetsCriteria(stats);

        //Assert
        assertTrue(meets);
    }

    @Test
    void shouldMeetWinStreakCriteria() {
        //Arrange
        UUID id = UUID.randomUUID();
        PlayerId playerId= PlayerId.generate();
        GameId gameId = GameId.generate();
        String criteriaJson = "{\"type\":\"WIN_STREAK\",\"threshold\":5}";
        Achievement achievement = Achievement.create(id, gameId, "Unstoppable", "Win 5 in a row", criteriaJson);
        PlayerGameStats stats = new PlayerGameStats(id, playerId, gameId, 10, 5, 100, 50, 3, 1, 5, 5);
        //Act
        boolean meets = achievement.meetsCriteria(stats);

        //Assert
        assertTrue(meets);
    }

    @Test
    void shouldMeetPerfectGameCriteria() {
        //Arrange
        UUID id = UUID.randomUUID();
        PlayerId playerId= PlayerId.generate();
        GameId gameId = GameId.generate();
        String criteriaJson = "{\"type\":\"PERFECT_GAME\",\"threshold\":1}";
        Achievement achievement = Achievement.create(id, gameId, "Flawless", "Get a perfect game", criteriaJson);
        PlayerGameStats stats = new PlayerGameStats(id, playerId, gameId, 10, 5, 100, 50, 3, 1, 2, 1);
        //Act
        boolean meets = achievement.meetsCriteria(stats);

        //Assert
        assertTrue(meets);
    }

    @Test
    void shouldNotMeetPerfectGameCriteria() {
        //Arrange
        UUID id = UUID.randomUUID();
        PlayerId playerId= PlayerId.generate();
        GameId gameId = GameId.generate();
        String criteriaJson = "{\"type\":\"PERFECT_GAME\",\"threshold\":1}";
        Achievement achievement = Achievement.create(id, gameId, "Flawless", "Get a perfect game", criteriaJson);
        PlayerGameStats stats = new PlayerGameStats(id, playerId, gameId, 10, 5, 100, 50, 3, 1, 2, 0);

        //Act
        boolean meets = achievement.meetsCriteria(stats);

        //Assert
        assertFalse(meets);
    }

    @Test
    void shouldNotCreateAchievementWithNullGameId() {
        //Arrange
        UUID id = UUID.randomUUID();
        String criteriaJson = "{\"type\":\"WINS_COUNT\",\"threshold\":5}";

        //Act & Assert
        assertThrows(NullPointerException.class, () ->
                Achievement.create(id, null, "Winner", "Win 5 games", criteriaJson)
        );
    }

    @Test
    void shouldNotCreateAchievementWithNullName() {
        //Arrange
        UUID id = UUID.randomUUID();
        GameId gameId = GameId.generate();
        String criteriaJson = "{\"type\":\"WINS_COUNT\",\"threshold\":5}";

        //Act & Assert
        assertThrows(NullPointerException.class, () ->
                Achievement.create(id, gameId, null, "Win 5 games", criteriaJson)
        );
    }

    @Test
    void shouldGenerateIdWhenNull() {
        //Arrange
        GameId gameId = GameId.generate();
        String criteriaJson = "{\"type\":\"WINS_COUNT\",\"threshold\":5}";

        //Act
        Achievement achievement = Achievement.create(null, gameId, "Winner", "Win 5 games", criteriaJson);

        //Assert
        assertNotNull(achievement.id());
    }

    @Test
    void shouldThrowExceptionForInvalidCriteriaJson() {
        //Arrange
        UUID id = UUID.randomUUID();
        GameId gameId = GameId.generate();
        String invalidJson = "not-valid-json";

        //Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                Achievement.create(id, gameId, "Winner", "Win games", invalidJson)
        );
    }
}