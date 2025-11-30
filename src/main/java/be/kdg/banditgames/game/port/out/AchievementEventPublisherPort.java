package be.kdg.banditgames.game.port.out;

import java.util.UUID;

public interface AchievementEventPublisherPort {
    void publishAchievementUnlocked(UUID playerId, UUID achievementId, String gameId);
}
