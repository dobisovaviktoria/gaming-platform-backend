package be.kdg.banditgames.game.port.out;

import be.kdg.banditgames.game.domain.Game;
import be.kdg.banditgames.game.domain.GameId;

import java.util.List;
import java.util.Optional;

public interface GameRepositoryPort {
    List<Game> findAllAvailableGames();
    Optional<Game> findById(GameId gameId);
    Game save(Game game);
    boolean existsById(GameId gameId);
}
