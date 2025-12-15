package be.kdg.banditgames.game.port.in.commands;

import be.kdg.banditgames.player.domain.PlayerGameStats;

import java.util.UUID;

public record EvaluateAchievementsCommand(
        UUID playerId,
        UUID gameId,
        PlayerGameStats playerStats
) {
    public EvaluateAchievementsCommand {
        if (playerId == null || gameId == null) {
            throw new IllegalArgumentException("Game has to have an ID and a player");
        }
    }
}
