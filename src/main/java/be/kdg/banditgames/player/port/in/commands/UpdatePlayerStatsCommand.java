package be.kdg.banditgames.player.port.in.commands;

import java.util.UUID;

public record UpdatePlayerStatsCommand(
        UUID playerId,
        String gameId,
        int score,
        int kills,
        boolean isPerfect
) {}
