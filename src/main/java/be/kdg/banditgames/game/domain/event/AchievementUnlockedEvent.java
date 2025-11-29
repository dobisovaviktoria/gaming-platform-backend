package be.kdg.banditgames.game.domain.event;

import java.util.UUID;

public record AchievementUnlockedEvent(
        UUID playerId,
        UUID achievementId,
        String gameId
) {}