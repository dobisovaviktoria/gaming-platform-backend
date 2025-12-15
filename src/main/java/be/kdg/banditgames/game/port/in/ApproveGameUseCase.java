package be.kdg.banditgames.game.port.in;

import be.kdg.banditgames.game.domain.Game;

import java.util.Optional;
import java.util.UUID;

public interface ApproveGameUseCase {
    Game approveGame(UUID gameId);
}
