package be.kdg.banditgames.game.domain.valueobject;

import java.util.UUID;

public record OwnerId(UUID id) {

    public static OwnerId fromString(String id) {
        return new OwnerId(UUID.fromString(id));
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
