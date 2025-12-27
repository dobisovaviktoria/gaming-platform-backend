package be.kdg.banditgames.game.adapter.out.game;

import be.kdg.banditgames.game.domain.Game;
import be.kdg.banditgames.game.port.out.LoadGamePort;
import be.kdg.banditgames.game.port.out.SaveGamePort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class GameJpaAdapter implements LoadGamePort, SaveGamePort {

    private final GameJpaRepository gameRepository;
    private final GameEntityMapper mapper;

    public GameJpaAdapter(
            GameJpaRepository gameRepository,
            GameEntityMapper mapper
    ) {
        this.gameRepository = gameRepository;
        this.mapper = mapper;
    }

    @Override
    public List<Game> findAll() {
        return gameRepository.findAll().stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Game> findAllApproved() {
        return gameRepository.findAllByApprovedIsTrue().stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Game> findAllNotApproved() {
        return gameRepository.findAllByApprovedIsFalse().stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Game> findById(UUID gameId) {
        return gameRepository.findById(gameId)
                .map(mapper::toDomain);
    }

    @Override
    public boolean existsById(UUID gameId) {
        return gameRepository.existsById(gameId);
    }

    @Override
    public Game save(Game game) {
        GameJpaEntity entity = mapper.toEntity(game);
        GameJpaEntity savedEntity = gameRepository.save(entity);
        return mapper.toDomain(savedEntity);
    }

    @Override
    public void delete(Game game) {
        GameJpaEntity entity = mapper.toEntity(game);
        gameRepository.delete(entity);
    }
}
