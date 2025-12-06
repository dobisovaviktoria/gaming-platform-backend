package be.kdg.banditgames.player.domain.valueobject;

import be.kdg.banditgames.player.domain.exceptions.InvalidUsernameFormatException;

public record Username(String value) {
    public Username {
        if (value == null || value.isBlank() || value.length() < 3) {
            throw new InvalidUsernameFormatException("Username must be at least 3 characters");
        }
    }
}
