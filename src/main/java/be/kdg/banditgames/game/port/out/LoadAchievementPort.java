package be.kdg.banditgames.game.port.out;

import be.kdg.banditgames.game.domain.Achievement;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadAchievementPort {
    List<Achievement> findByGameId(UUID gameId);
    Optional<Achievement> findById(UUID id);
}
