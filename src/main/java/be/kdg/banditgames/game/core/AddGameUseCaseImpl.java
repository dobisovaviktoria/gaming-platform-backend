package be.kdg.banditgames.game.core;

import be.kdg.banditgames.game.domain.Game;
import be.kdg.banditgames.game.port.in.AddGameUseCase;
import be.kdg.banditgames.game.port.in.commands.AddGameCommand;
import be.kdg.banditgames.game.port.out.SaveGamePort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AddGameUseCaseImpl implements AddGameUseCase {
    private final SaveGamePort saveGamePort;

    public AddGameUseCaseImpl(SaveGamePort saveGamePort) {
        this.saveGamePort = saveGamePort;
    }

    @Override
    @Transactional
    public Game addGame(AddGameCommand addGameCommand) {
        return saveGamePort.save(Game.create(addGameCommand.owner(), addGameCommand.name(), addGameCommand.url(), addGameCommand.pictureUrl(), addGameCommand.description(), addGameCommand.rules(), addGameCommand.maxPlayers()));
    }
}
