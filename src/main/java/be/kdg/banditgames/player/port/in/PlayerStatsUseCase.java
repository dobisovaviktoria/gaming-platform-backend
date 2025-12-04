package be.kdg.banditgames.player.port.in;

import be.kdg.banditgames.messaging.GameCompletionMessage;
import be.kdg.banditgames.player.domain.PlayerGameStats;

import java.util.UUID;

public interface PlayerStatsUseCase {
    PlayerGameStats getStats(UUID playerId, String gameId);
    void recordGameCompletion(GameCompletionMessage message);
}
