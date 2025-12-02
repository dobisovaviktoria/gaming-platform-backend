package be.kdg.banditgames.gamesession.port.out;

import be.kdg.banditgames.gamesession.domain.GameRules;

import java.util.Optional;
import java.util.UUID;

public interface GameRulesRepositoryPort {
    Optional<GameRules> findByGameId(UUID gameId);
}
