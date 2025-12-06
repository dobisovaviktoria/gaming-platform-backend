package be.kdg.banditgames.gamesession.adapter.out.gameRules;

import be.kdg.banditgames.gamesession.domain.valueobject.GameRules;
import be.kdg.banditgames.gamesession.port.out.LoadGameRulesPort;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class GameRulesJpaAdapter implements LoadGameRulesPort {

    private final GameRulesJpaRepository repository;

    public GameRulesJpaAdapter(GameRulesJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<GameRules> getByGameId(UUID gameId) {
        return repository.findById(gameId)
                .map(entity -> new GameRules(entity.getGameId(), entity.getMaxPlayers()));
    }
}