package be.kdg.banditgames.player.adapter.in.response;

import java.time.LocalDateTime;
import java.util.UUID;

public record AchievementDto(
        UUID id,
        String name,
        String description,
        String criteria,
        boolean unlocked,
        LocalDateTime unlockedAt
) {}
