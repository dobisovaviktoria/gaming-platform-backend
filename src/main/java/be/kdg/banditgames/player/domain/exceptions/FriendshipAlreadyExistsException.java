package be.kdg.banditgames.player.domain.exceptions;

import be.kdg.banditgames.player.domain.valueobject.PlayerId;

public class FriendshipAlreadyExistsException extends RuntimeException {
    public FriendshipAlreadyExistsException(PlayerId requesterId, PlayerId recipientId) {
        super("Friendship already exists between players " + requesterId + " and " + recipientId);
    }
}