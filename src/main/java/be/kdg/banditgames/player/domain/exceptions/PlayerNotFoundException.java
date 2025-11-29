package be.kdg.banditgames.player.domain.exceptions;

import be.kdg.banditgames.player.domain.valueobject.PlayerId;

public class PlayerNotFoundException extends RuntimeException {
    public PlayerNotFoundException(PlayerId playerId) {
        super("Player with ID " + playerId + " not found");
    }
    
    public PlayerNotFoundException(String authId) {
        super("Player with Auth ID " + authId + " not found");
    }
}
