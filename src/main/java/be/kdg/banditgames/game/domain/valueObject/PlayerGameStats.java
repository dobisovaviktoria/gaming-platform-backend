package be.kdg.banditgames.game.domain.valueObject;

public record PlayerGameStats(
        int wins,
        int losses,
        int draws,
        int gamesPlayed,
        int totalScore,
        int totalKills,
        int currentWinStreak,
        int perfectGames
) {
    public static PlayerGameStats empty() {
        return new PlayerGameStats(0, 0, 0, 0, 0, 0, 0, 0);
    }

    public PlayerGameStats withWin(int score, int kills, boolean isPerfect) {
        return new PlayerGameStats(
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

    public PlayerGameStats withLoss() {
        return new PlayerGameStats(
                wins,
                losses + 1,
                draws,
                gamesPlayed + 1,
                totalScore,
                totalKills,
                0, // reset win streak
                perfectGames
        );
    }

    public PlayerGameStats withDraw() {
        return new PlayerGameStats(
                wins,
                losses,
                draws + 1,
                gamesPlayed + 1,
                totalScore,
                totalKills,
                0, // reset win streak on draw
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
}