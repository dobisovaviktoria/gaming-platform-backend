package be.kdg.banditgames.gamesession.port.out;

import be.kdg.banditgames.gamesession.domain.GameSession;
import be.kdg.banditgames.gamesession.domain.valueobject.GameSessionId;

import java.util.Optional;

public interface GameSessionRepositoryPort {
    GameSession save(GameSession session);
    Optional<GameSession> findById(GameSessionId id);
}
