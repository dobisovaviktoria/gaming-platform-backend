package be.kdg.banditgames.player.domain;

import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.game.domain.valueobject.GameId;
import org.junit.jupiter.api.Test;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PlayerGameStatsTest {
    @Test
    void shouldCreateEmptyPlayerGameStats() {
        PlayerId playerId = PlayerId.generate();
        GameId gameId = new GameId(UUID.randomUUID());

        PlayerGameStats stats = PlayerGameStats.empty(playerId, gameId);

        assertEquals(0, stats.wins());
        assertEquals(0, stats.losses());
        assertEquals(0, stats.draws());
        assertEquals(0, stats.gamesPlayed());
    }

    @Test
    void shouldRecordWin() {
        PlayerId playerId = PlayerId.generate();
        GameId gameId = new GameId(UUID.randomUUID());
        PlayerGameStats stats = PlayerGameStats.empty(playerId, gameId);

        PlayerGameStats updated = stats.withWin(playerId, gameId, 100, 5, false);

        assertEquals(1, updated.wins());
        assertEquals(1, updated.gamesPlayed());
        assertEquals(100, updated.totalScore());
        assertEquals(5, updated.totalKills());
        assertEquals(1, updated.currentWinStreak());
    }

    @Test
    void shouldRecordWinStreak() {
        PlayerId playerId = PlayerId.generate();
        GameId gameId = new GameId(UUID.randomUUID());
        PlayerGameStats stats = PlayerGameStats.empty(playerId, gameId);

        PlayerGameStats updated1 = stats.withWin(playerId, gameId, 100, 5, false);
        PlayerGameStats updated2 = updated1.withWin(playerId, gameId, 100, 5, false);

        assertEquals(2, updated2.currentWinStreak());
    }

    @Test
    void shouldRecordPerfectGame() {
        PlayerId playerId = PlayerId.generate();
        GameId gameId = new GameId(UUID.randomUUID());
        PlayerGameStats stats = PlayerGameStats.empty(playerId, gameId);

        PlayerGameStats updated = stats.withWin(playerId, gameId, 100, 5, true);

        assertEquals(1, updated.perfectGames());
    }

    @Test
    void shouldRecordLoss() {
        PlayerId playerId = PlayerId.generate();
        GameId gameId = new GameId(UUID.randomUUID());
        PlayerGameStats stats = PlayerGameStats.empty(playerId, gameId);

        PlayerGameStats updated = stats.withLoss(playerId, gameId);

        assertEquals(1, updated.losses());
        assertEquals(0, updated.currentWinStreak());
    }

    @Test
    void shouldResetWinStreakOnLoss() {
        PlayerId playerId = PlayerId.generate();
        GameId gameId = new GameId(UUID.randomUUID());
        PlayerGameStats stats = PlayerGameStats.empty(playerId, gameId);
        stats = stats.withWin(playerId, gameId, 100, 5, false);
        stats = stats.withWin(playerId, gameId, 100, 5, false);

        PlayerGameStats updated = stats.withLoss(playerId, gameId);

        assertEquals(0, updated.currentWinStreak());
    }

    @Test
    void shouldRecordDraw() {
        PlayerId playerId = PlayerId.generate();
        GameId gameId = new GameId(UUID.randomUUID());
        PlayerGameStats stats = PlayerGameStats.empty(playerId, gameId);

        PlayerGameStats updated = stats.withDraw(playerId, gameId);

        assertEquals(1, updated.draws());
        assertEquals(1, updated.gamesPlayed());
    }

    @Test
    void shouldCalculateWinRate() {
        PlayerId playerId = PlayerId.generate();
        GameId gameId = new GameId(UUID.randomUUID());
        PlayerGameStats stats = PlayerGameStats.empty(playerId, gameId);
        stats = stats.withWin(playerId, gameId, 100, 5, false);
        stats = stats.withLoss(playerId, gameId);

        double winRate = stats.getWinRate();

        assertEquals(50.0, winRate);
    }

    @Test
    void shouldReturnZeroWinRateWhenNoGamesPlayed() {
        PlayerId playerId = PlayerId.generate();
        GameId gameId = new GameId(UUID.randomUUID());
        PlayerGameStats stats = PlayerGameStats.empty(playerId, gameId);

        double winRate = stats.getWinRate();

        assertEquals(0.0, winRate);
    }

    @Test
    void shouldCalculateAverageScore() {
        PlayerId playerId = PlayerId.generate();
        GameId gameId = new GameId(UUID.randomUUID());
        PlayerGameStats stats = PlayerGameStats.empty(playerId, gameId);
        stats = stats.withWin(playerId, gameId, 100, 5, false);
        stats = stats.withWin(playerId, gameId, 200, 10, false);

        int avgScore = stats.getAverageScore();

        assertEquals(150, avgScore);
    }
}
