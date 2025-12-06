package be.kdg.banditgames.player.domain.valueobject;

import be.kdg.banditgames.player.domain.exceptions.InvalidEmailFormatException;

public record Email(String value) {
    public Email {
        if (value == null || !value.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new InvalidEmailFormatException("Invalid email format");
        }
    }
}
