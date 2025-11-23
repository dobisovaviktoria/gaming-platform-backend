package be.kdg.banditgames.player.domain.valueobject;

import java.util.UUID;

public record PlayerId(UUID value) {
    public static PlayerId generate() {
        return new PlayerId(UUID.randomUUID());
    }
    
    public static PlayerId fromString(String id) {
        return new PlayerId(UUID.fromString(id));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
