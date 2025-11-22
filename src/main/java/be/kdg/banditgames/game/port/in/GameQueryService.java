package be.kdg.banditgames.game.port.in;

import be.kdg.banditgames.game.domain.Game;
import be.kdg.banditgames.game.domain.GameId;

import java.util.List;
import java.util.Optional;

public interface GameQueryService {
    List<Game> getAvailableGames();
    Optional<Game> getGameById(GameId gameId);
}
