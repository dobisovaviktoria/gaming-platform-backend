package be.kdg.banditgames.game.port.in;

import be.kdg.banditgames.game.domain.valueObject.PlayerGameStats;

import java.util.UUID;

public interface EvaluateAchievementsUseCase {
    void evaluateAchievements(UUID playerId, String gameId, PlayerGameStats stats);
}
