package be.kdg.banditgames.gamesession.domain.valueobject;

import be.kdg.banditgames.gamesession.domain.exceptions.NoIdException;

import java.util.UUID;

public record GameSessionId(UUID value) {
    public static GameSessionId generate() {
        return new GameSessionId(UUID.randomUUID());
    }

    public static GameSessionId from(UUID uuid) {
        if (uuid == null) {
            throw new NoIdException("UUID cannot be null");
        }
        return new GameSessionId(uuid);
    }
}