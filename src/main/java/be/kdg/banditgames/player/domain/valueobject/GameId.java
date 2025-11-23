package be.kdg.banditgames.player.domain.valueobject;

import java.util.UUID;

public record GameId(UUID value) {
    public static GameId generate() {
        return new GameId(UUID.randomUUID());
    }
    
    public static GameId fromString(String id) {
        return new GameId(UUID.fromString(id));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
