package be.kdg.banditgames.gamesession.port.in;

import java.util.UUID;

public record CheckLobbyStatusCommand(
        UUID gameId,
        UUID playerId
) {
    public CheckLobbyStatusCommand {
        if (gameId == null || playerId == null) {
            throw new IllegalArgumentException("Game must have an ID and a player");
        }
    }
}
