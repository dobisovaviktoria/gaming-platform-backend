package be.kdg.banditgames.game.port.out;

import be.kdg.banditgames.game.domain.Achievement;

public interface SaveAchievementPort {
    Achievement save(Achievement achievement);
}