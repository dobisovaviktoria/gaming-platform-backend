package be.kdg.banditgames.gamesession.port.out;

import be.kdg.banditgames.gamesession.domain.valueobject.GameRules;

import java.util.Optional;
import java.util.UUID;

public interface LoadGameRulesPort {
    Optional<GameRules> getByGameId(UUID gameId);
}
