package be.kdg.banditgames.game.core;

import be.kdg.banditgames.game.domain.Game;
import be.kdg.banditgames.game.domain.valueObject.GameId;
import be.kdg.banditgames.game.port.in.GameQueryService;
import be.kdg.banditgames.game.port.in.commands.AddGameCommand;
import be.kdg.banditgames.game.port.out.GameRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class GameQueryServiceImpl implements GameQueryService {
    
    private final GameRepositoryPort gameRepositoryPort;
    
    public GameQueryServiceImpl(GameRepositoryPort gameRepositoryPort) {
        this.gameRepositoryPort = gameRepositoryPort;
    }

    @Override
    @Transactional
    public List<Game> getAllGames() {
        return gameRepositoryPort.findAll();
    }
    
    @Override
    @Transactional
    public Optional<Game> getGameById(GameId gameId) {
        return gameRepositoryPort.findById(gameId);
    }

    @Override
    @Transactional
    public Game addGame(AddGameCommand addGameCommand) {
        return gameRepositoryPort.save(Game.createGame(addGameCommand.owner(), addGameCommand.name(), addGameCommand.url(), addGameCommand.pictureUrl(), addGameCommand.description(), addGameCommand.rules(), addGameCommand.maxPlayers()));
    }
}
