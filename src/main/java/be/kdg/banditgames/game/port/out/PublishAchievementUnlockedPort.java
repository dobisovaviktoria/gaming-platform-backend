package be.kdg.banditgames.game.port.out;

import java.util.UUID;

public interface PublishAchievementUnlockedPort {
    void publishAchievementUnlocked(UUID playerId, UUID achievementId, UUID gameId);
}
