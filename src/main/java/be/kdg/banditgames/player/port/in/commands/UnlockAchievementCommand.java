package be.kdg.banditgames.player.port.in.commands;

import java.util.UUID;

public record UnlockAchievementCommand(UUID playerId, UUID achievementId) {}
