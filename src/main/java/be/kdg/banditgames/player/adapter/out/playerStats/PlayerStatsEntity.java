package be.kdg.banditgames.player.adapter.out.playerStats;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "player_stats",
        uniqueConstraints = @UniqueConstraint(columnNames = {"player_id", "game_id"}))
public class PlayerStatsEntity {

    @Id
    private UUID id;

    @Column(name = "player_id", nullable = false)
    private UUID playerId;

    @Column(name = "game_id", nullable = false)
    private String gameId;

    @Column(nullable = false)
    private int wins = 0;

    @Column(nullable = false)
    private int losses = 0;

    @Column(nullable = false)
    private int draws = 0;

    @Column(nullable = false)
    private int gamesPlayed = 0;

    @Column(nullable = false)
    private int totalScore = 0;

    @Column(nullable = false)
    private int totalKills = 0;

    @Column(nullable = false)
    private int currentWinStreak = 0;

    @Column(nullable = false)
    private int perfectGames = 0;

    public PlayerStatsEntity() {}

    public PlayerStatsEntity(UUID id, UUID playerId, String gameId, int wins, int losses, int draws, int gamesPlayed, int totalScore, int totalKills, int currentWinStreak, int perfectGames) {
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

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public void setPlayerId(UUID playerId) {
        this.playerId = playerId;
    }

    public String getGameId() {
        return gameId;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    public int getWins() {
        return wins;
    }

    public void setWins(int wins) {
        this.wins = wins;
    }

    public int getLosses() {
        return losses;
    }

    public void setLosses(int losses) {
        this.losses = losses;
    }

    public int getGamesPlayed() {
        return gamesPlayed;
    }

    public void setGamesPlayed(int gamesPlayed) {
        this.gamesPlayed = gamesPlayed;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(int totalScore) {
        this.totalScore = totalScore;
    }

    public int getTotalKills() {
        return totalKills;
    }

    public void setTotalKills(int totalKills) {
        this.totalKills = totalKills;
    }

    public int getCurrentWinStreak() {
        return currentWinStreak;
    }

    public void setCurrentWinStreak(int currentWinStreak) {
        this.currentWinStreak = currentWinStreak;
    }

    public int getPerfectGames() {
        return perfectGames;
    }

    public void setPerfectGames(int perfectGames) {
        this.perfectGames = perfectGames;
    }

    public int getDraws() {
        return draws;
    }

    public void setDraws(int draws) {
        this.draws = draws;
    }
}
