package be.kdg.banditgames.gamesession.port.out;

import be.kdg.banditgames.gamesession.domain.GameSession;

public interface SaveGameSessionPort {
    GameSession save(GameSession session);
}
