package be.kdg.banditgames.player.domain.valueobject;

import java.util.UUID;

public record FriendshipId(UUID value) {
    public static FriendshipId generate() {
        return new FriendshipId(UUID.randomUUID());
    }

    public static FriendshipId fromString(String id) {
        return new FriendshipId(UUID.fromString(id));
    }
    @Override
    public String toString() {
        return value.toString();
    }
}