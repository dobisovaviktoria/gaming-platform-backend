package be.kdg.banditgames.player.adapter.in.response;

import java.util.UUID;

public record PlayerStatsResponse(
        UUID playerId,
        String gameId,
        int wins,
        int losses,
        int gamesPlayed,
        int totalScore,
        int totalKills,
        int currentWinStreak,
        int perfectGames
) {}
