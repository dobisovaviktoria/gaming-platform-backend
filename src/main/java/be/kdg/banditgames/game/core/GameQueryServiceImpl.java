package be.kdg.banditgames.game.core;

import be.kdg.banditgames.game.domain.Game;
import be.kdg.banditgames.game.domain.GameId;
import be.kdg.banditgames.game.port.in.GameQueryService;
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
    public List<Game> getAvailableGames() {
        return gameRepositoryPort.findAllAvailableGames();
    }
    
    @Override
    @Transactional
    public Optional<Game> getGameById(GameId gameId) {
        return gameRepositoryPort.findById(gameId);
    }
}
