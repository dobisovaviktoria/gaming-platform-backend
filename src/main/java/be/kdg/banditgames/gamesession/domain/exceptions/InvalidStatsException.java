package be.kdg.banditgames.gamesession.domain.exceptions;

public class InvalidStatsException extends RuntimeException {
    public InvalidStatsException(String message) {
        super(message);
    }
}
