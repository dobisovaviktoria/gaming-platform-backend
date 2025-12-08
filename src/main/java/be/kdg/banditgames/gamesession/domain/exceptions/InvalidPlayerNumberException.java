package be.kdg.banditgames.gamesession.domain.exceptions;

public class InvalidPlayerNumberException extends RuntimeException {
    public InvalidPlayerNumberException(String message) {
        super(message);
    }
}
