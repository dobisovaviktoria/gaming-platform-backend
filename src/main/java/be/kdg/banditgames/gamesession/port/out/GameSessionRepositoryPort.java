package be.kdg.banditgames.gamesession.port.out;

import be.kdg.banditgames.gamesession.domain.GameSession;
import be.kdg.banditgames.gamesession.domain.valueobject.GameSessionId;

import java.util.Optional;
import java.util.UUID;

public interface GameSessionRepositoryPort {
    GameSession save(GameSession session);
    Optional<GameSession> findById(GameSessionId id);
    Optional<GameSession> findInProgressSessionByGameAndPlayer(String gameId, UUID playerId);
}
