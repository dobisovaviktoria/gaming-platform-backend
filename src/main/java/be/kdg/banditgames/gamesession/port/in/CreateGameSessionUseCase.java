package be.kdg.banditgames.gamesession.port.in;

import be.kdg.banditgames.gamesession.domain.GameSession;

public interface CreateGameSessionUseCase {
    GameSession createSession(CreateGameSessionCommand command);
}
