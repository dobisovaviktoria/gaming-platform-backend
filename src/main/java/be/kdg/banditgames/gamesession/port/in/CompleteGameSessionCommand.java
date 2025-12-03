package be.kdg.banditgames.gamesession.port.in;

import be.kdg.banditgames.gamesession.domain.exceptions.NoIdException;

import java.util.UUID;

public record CompleteGameSessionCommand(
        UUID sessionId,
        UUID winnerId
) {
    public CompleteGameSessionCommand {
        if (sessionId == null) {
            throw new NoIdException("sessionId cannot be null");
        }
        if (winnerId == null) {
            throw new NoIdException("winnerId cannot be null");
        }
    }
}
