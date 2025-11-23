package be.kdg.banditgames.player.domain.valueobject;

public record Username(String value) {
    public Username {
        if (value == null || value.isBlank() || value.length() < 3) {
            throw new IllegalArgumentException("Username must be at least 3 characters");
        }
    }
}
