package be.kdg.banditgames.player.port.out;

import be.kdg.banditgames.player.domain.PlayerAchievementProgress;

public interface SavePlayerAchievementPort {
    PlayerAchievementProgress save(PlayerAchievementProgress progress);
}
