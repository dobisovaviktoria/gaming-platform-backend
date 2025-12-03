package be.kdg.banditgames.game.port.in;

import be.kdg.banditgames.game.domain.Game;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RetrieveGameUseCase {
    List<Game> getAllGames();
    Optional<Game> getGameById(UUID gameId);
}
