package be.kdg.banditgames.gamesession.domain.valueobject;

import java.util.UUID;

public record GameSessionId(UUID value) {
    public static GameSessionId generate() {
        return new GameSessionId(UUID.randomUUID());
    }

    public static GameSessionId from(UUID uuid) {
        return new GameSessionId(uuid);
    }
}