package be.kdg.banditgames.game.port.in;

import be.kdg.banditgames.game.domain.Game;
import be.kdg.banditgames.game.port.in.commands.AddGameCommand;

public interface AddGameUseCase {
    Game addGame(AddGameCommand addGameCommand);
}
