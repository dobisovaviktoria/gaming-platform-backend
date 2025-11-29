package be.kdg.banditgames.player.domain.exceptions;


import be.kdg.banditgames.player.domain.valueobject.FriendshipId;

public class FriendshipNotFoundException extends RuntimeException {
    public FriendshipNotFoundException(FriendshipId friendshipId) {
        super("Friendship with ID " + friendshipId + " not found");
    }
}
