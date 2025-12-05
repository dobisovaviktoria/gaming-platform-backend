package be.kdg.banditgames.gamesession.domain.valueobject;

import be.kdg.banditgames.gamesession.domain.exceptions.InvalidStatsException;

public record SessionPlayerStats(int score, int kills) {
    public SessionPlayerStats {
        if (score < 0) {
            throw new InvalidStatsException("Score cannot be negative");
        }
        if (kills < 0) {
            throw new InvalidStatsException("Kills cannot be negative");
        }
    }

    public static SessionPlayerStats initial() {
        return new SessionPlayerStats(0, 0);
    }

    public SessionPlayerStats addScore(int points) {
        if (points < 0) {
            throw new InvalidStatsException("Score cannot be negative");
        }
        return new SessionPlayerStats(score + points, kills);
    }

    public SessionPlayerStats addKills(int newKills) {
        if (newKills < 0) {
            throw new InvalidStatsException("newKills cannot be negative");
        }
        return new SessionPlayerStats(score, kills + newKills);
    }
}
