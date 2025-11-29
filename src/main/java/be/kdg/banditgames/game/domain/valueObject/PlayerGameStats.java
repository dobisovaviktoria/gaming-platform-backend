package be.kdg.banditgames.game.domain.valueObject;

public record PlayerGameStats(
        int wins,
        int losses,
        int gamesPlayed,
        int totalScore,
        int totalKills,
        int currentWinStreak,
        int perfectGames
) {
    public static PlayerGameStats empty() {
        return new PlayerGameStats(0, 0, 0, 0, 0, 0, 0);
    }

    public PlayerGameStats withWin(int score, int kills, boolean isPerfect) {
        return new PlayerGameStats(
                wins + 1,
                losses,
                gamesPlayed + 1,
                totalScore + score,
                totalKills + kills,
                currentWinStreak + 1,
                isPerfect ? perfectGames + 1 : perfectGames
        );
    }

    public PlayerGameStats withLoss(int score, int kills) {
        return new PlayerGameStats(
                wins,
                losses + 1,
                gamesPlayed + 1,
                totalScore + score,
                totalKills + kills,
                0, // reset streak
                perfectGames
        );
    }
}
