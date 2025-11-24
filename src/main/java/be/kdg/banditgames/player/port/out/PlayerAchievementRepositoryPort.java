package be.kdg.banditgames.player.port.out;

import be.kdg.banditgames.player.domain.model.PlayerAchievementProgress;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;

import java.util.List;
import java.util.Optional;

public interface PlayerAchievementRepositoryPort {
    Optional<PlayerAchievementProgress> findByPlayerIdAndAchievementId(PlayerId playerId, String achievementId);
    PlayerAchievementProgress save(PlayerAchievementProgress progress);
    List<PlayerAchievementProgress> findByPlayerId(PlayerId playerId);
}
