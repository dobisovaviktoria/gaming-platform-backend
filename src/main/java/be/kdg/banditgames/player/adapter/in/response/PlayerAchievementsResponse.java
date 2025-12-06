package be.kdg.banditgames.player.adapter.in.response;

import java.util.List;
import java.util.UUID;

public record PlayerAchievementsResponse(
        UUID playerId,
        String gameId,
        List<AchievementDto> achievements,
        long unlockedCount,
        long totalCount
) {}
