package be.kdg.banditgames.gamesession.domain;

public record SessionPlayerStats(int score, int kills) {
    public static SessionPlayerStats initial() {
        return new SessionPlayerStats(0, 0);
    }

    public SessionPlayerStats addScore(int points) {
        return new SessionPlayerStats(score + points, kills);
    }

    public SessionPlayerStats addKills(int newKills) {
        return new SessionPlayerStats(score, kills + newKills);
    }
}
