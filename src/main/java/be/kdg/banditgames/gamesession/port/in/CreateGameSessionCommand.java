package be.kdg.banditgames.gamesession.port.in;

import be.kdg.banditgames.gamesession.domain.exceptions.NoIdException;

import java.util.List;
import java.util.UUID;

public record CreateGameSessionCommand(
        String gameId,
        List<UUID> playerIds
) {
    public CreateGameSessionCommand {
        if (gameId == null || gameId.isBlank()) {
            throw new NoIdException("Game ID cannot be null or blank");
        }
        if (playerIds == null || playerIds.isEmpty()) {
            throw new NoIdException("Player IDs cannot be null or empty");
        }
    }
}
