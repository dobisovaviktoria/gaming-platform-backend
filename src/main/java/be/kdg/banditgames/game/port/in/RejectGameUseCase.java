package be.kdg.banditgames.game.port.in;

import be.kdg.banditgames.game.domain.Game;

import java.util.UUID;

public interface RejectGameUseCase {
    void rejectGame(UUID gameId);
}
