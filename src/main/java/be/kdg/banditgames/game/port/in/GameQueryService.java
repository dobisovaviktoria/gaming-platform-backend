package be.kdg.banditgames.game.port.in;

import be.kdg.banditgames.game.domain.Game;
import be.kdg.banditgames.game.domain.valueObject.GameId;
import be.kdg.banditgames.game.port.in.commands.AddGameCommand;

import java.util.List;
import java.util.Optional;

public interface GameQueryService {
    List<Game> getAllGames();
    Optional<Game> getGameById(GameId gameId);
    Game addGame(AddGameCommand addGameCommand);
}
