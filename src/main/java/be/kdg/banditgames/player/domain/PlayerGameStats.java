package be.kdg.banditgames.player.domain;

import be.kdg.banditgames.player.domain.valueobject.GameId;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;

import java.util.UUID;

public class PlayerGameStats {
    UUID id;
    PlayerId playerId;
    GameId gameId;
    int wins;
    int losses;
    int draws;
    int gamesPlayed;
    int totalScore;
    int totalKills;
    int currentWinStreak;
    int perfectGames;

    public PlayerGameStats(UUID id, PlayerId playerId, GameId gameId, int wins, int losses, int draws, int gamesPlayed, int totalScore, int totalKills, int currentWinStreak, int perfectGames) {
        this.id = id;
        this.playerId = playerId;
        this.gameId = gameId;
        this.wins = wins;
        this.losses = losses;
        this.draws = draws;
        this.gamesPlayed = gamesPlayed;
        this.totalScore = totalScore;
        this.totalKills = totalKills;
        this.currentWinStreak = currentWinStreak;
        this.perfectGames = perfectGames;
    }

    public static PlayerGameStats empty(PlayerId playerId, GameId gameId) {
        return new PlayerGameStats(UUID.randomUUID(), playerId, gameId, 0, 0, 0, 0, 0, 0, 0, 0);
    }

    public PlayerGameStats withWin(PlayerId playerId, GameId gameId, int score, int kills, boolean isPerfect) {
        return new PlayerGameStats(
                UUID.randomUUID(),
                playerId,
                gameId,
                wins + 1,
                losses,
                draws,
                gamesPlayed + 1,
                totalScore + score,
                totalKills + kills,
                currentWinStreak + 1,
                isPerfect ? perfectGames + 1 : perfectGames
        );
    }

    public PlayerGameStats withLoss(PlayerId playerId, GameId gameId) {
        return new PlayerGameStats(
                UUID.randomUUID(),
                playerId,
                gameId,
                wins,
                losses + 1,
                draws,
                gamesPlayed + 1,
                totalScore,
                totalKills,
                0,
                perfectGames
        );
    }

    public PlayerGameStats withDraw(PlayerId playerId, GameId gameId) {
        return new PlayerGameStats(
                UUID.randomUUID(),
                playerId,
                gameId,
                wins,
                losses,
                draws + 1,
                gamesPlayed + 1,
                totalScore,
                totalKills,
                0,
                perfectGames
        );
    }

    public double getWinRate() {
        if (gamesPlayed == 0) return 0.0;
        return (double) wins / gamesPlayed * 100;
    }

    public double getLossRate() {
        if (gamesPlayed == 0) return 0.0;
        return (double) losses / gamesPlayed * 100;
    }

    public double getDrawRate() {
        if (gamesPlayed == 0) return 0.0;
        return (double) draws / gamesPlayed * 100;
    }

    public int getAverageScore() {
        if (gamesPlayed == 0) return 0;
        return totalScore / gamesPlayed;
    }

    public UUID id() {
        return id;
    }

    public PlayerId playerId() {
        return playerId;
    }

    public GameId gameId() {
        return gameId;
    }

    public int wins() {
        return wins;
    }

    public int losses() {
        return losses;
    }

    public int draws() {
        return draws;
    }

    public int gamesPlayed() {
        return gamesPlayed;
    }

    public int totalScore() {
        return totalScore;
    }

    public int totalKills() {
        return totalKills;
    }

    public int currentWinStreak() {
        return currentWinStreak;
    }

    public int perfectGames() {
        return perfectGames;
    }
}