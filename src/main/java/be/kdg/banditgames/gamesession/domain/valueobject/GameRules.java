package be.kdg.banditgames.gamesession.domain.valueobject;

import be.kdg.banditgames.gamesession.domain.exceptions.InvalidPlayerNumberException;
import be.kdg.banditgames.gamesession.domain.exceptions.NoIdException;

import java.util.UUID;

public record GameRules(
        UUID gameId,
        int maxPlayers
) {
    public GameRules {
        if (gameId == null) {
            throw new NoIdException("Game ID cannot be null");
        }
        if (maxPlayers < 2) {
            throw new InvalidPlayerNumberException("There must be at least 2 players");
        }
    }
}
