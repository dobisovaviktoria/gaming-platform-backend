package be.kdg.banditgames.game.port.out;

import be.kdg.banditgames.game.domain.Achievement;

import java.util.List;
import java.util.Optional;

public interface AchievementRepositoryPort {
    List<Achievement> findByGameId(String gameId);
    Optional<Achievement> findById(String achievementId);
    Achievement save(Achievement achievement);
}
