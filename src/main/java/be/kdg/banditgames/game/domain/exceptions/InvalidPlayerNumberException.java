package be.kdg.banditgames.game.domain.exceptions;

public class InvalidPlayerNumberException extends RuntimeException {
    public InvalidPlayerNumberException(String message) {
        super(message);
    }
}
