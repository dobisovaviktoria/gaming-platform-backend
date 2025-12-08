package be.kdg.banditgames.player.port.out;

import be.kdg.banditgames.player.domain.PlayerAchievementProgress;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;

import java.util.List;
import java.util.Optional;

public interface LoadPlayerAchievementPort {
    Optional<PlayerAchievementProgress> findByPlayerIdAndAchievementId(PlayerId playerId, String achievementId);
    List<PlayerAchievementProgress> findByPlayerId(PlayerId playerId);
}
