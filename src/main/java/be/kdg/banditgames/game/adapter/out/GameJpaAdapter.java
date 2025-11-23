package be.kdg.banditgames.game.adapter.out;

import be.kdg.banditgames.game.domain.Game;
import be.kdg.banditgames.game.domain.GameId;
import be.kdg.banditgames.game.port.out.GameRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class GameJpaAdapter implements GameRepositoryPort {
    
    private final GameRepository gameRepository;
    private final GameEntityMapper gameEntityMapper;
    
    public GameJpaAdapter(GameRepository gameRepository, GameEntityMapper gameEntityMapper) {
        this.gameRepository = gameRepository;
        this.gameEntityMapper = gameEntityMapper;
    }
    
    @Override
    public List<Game> findAllAvailableGames() {
        return gameRepository.findByIsAvailableTrue().stream()
                .map(gameEntityMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Game> findById(GameId gameId) {
        return gameRepository.findById(gameId.value())
                .map(gameEntityMapper::toDomain);
    }


    // for now we are not saving games from the application, but this method is here for future use
    @Override
    public Game save(Game game) {
        GameEntity entity = gameEntityMapper.toEntity(game);
        GameEntity savedEntity = gameRepository.save(entity);
        return gameEntityMapper.toDomain(savedEntity);
    }

    @Override
    public boolean existsById(GameId gameId) {
        return gameRepository.existsById(gameId.value());
    }
}
