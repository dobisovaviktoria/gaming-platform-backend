package be.kdg.banditgames.game.port.out;

import be.kdg.banditgames.game.domain.Achievement;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AchievementRepositoryPort {
    List<Achievement> findByGameId(String gameId);

    Optional<Achievement> findById(UUID id);

    Achievement save(Achievement achievement);
}
